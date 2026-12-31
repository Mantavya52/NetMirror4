package com.example.netmirror4.ui.trailer;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.Lifecycle;

import com.example.netmirror4.R;
import com.example.netmirror4.ui.base.N4BaseActivity;
import com.example.netmirror4.ui.common.N4Navigator;

/**
 * Plays a trailer full screen inside the app with YouTube's own embedded player. Starts by
 * itself with sound. Videos that can't be embedded offer "Open in YouTube" instead.
 */
public class N4TrailerActivity extends N4BaseActivity {

    private static final String N4_EXTRA_KEY = "n4_trailer_key";
    private static final String N4_VIDEO_ID = "[A-Za-z0-9_-]+";
    /** Shows the error if the player hasn't loaded by then (e.g. no connection). */
    private static final long N4_LOAD_TIMEOUT_MS = 20_000;

    /** YouTube's IFrame player; it tells {@link N4Bridge} when it's ready or fails. */
    private static final String N4_PAGE = "<!DOCTYPE html><html><head>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<meta name='referrer' content='strict-origin-when-cross-origin'>"
            + "<style>html,body{margin:0;height:100%;background:#000;overflow:hidden}"
            + "#player{position:absolute;top:0;left:0;width:100%;height:100%;border:0}</style>"
            + "</head><body><div id='player'></div><script>"
            + "var player;"
            + "function onYouTubeIframeAPIReady(){player=new YT.Player('player',{"
            + "width:'100%',height:'100%',videoId:'{id}',"
            + "playerVars:{autoplay:1,playsinline:1,fs:0,rel:0,origin:'{origin}'},"
            + "events:{onReady:function(e){App.onReady();e.target.playVideo();},"
            + "onError:function(){App.onError();}}});}"
            + "</script><script src='https://www.youtube.com/iframe_api' "
            + "onerror='App.onError()'></script></body></html>";

    private WebView n4Player;
    private View n4Progress;
    private View n4Error;
    private final Runnable n4Timeout = this::showError;

    @NonNull
    public static Intent intent(@NonNull Context context, @NonNull String youtubeKey) {
        return new Intent(context, N4TrailerActivity.class).putExtra(N4_EXTRA_KEY, youtubeKey);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String key = getIntent().getStringExtra(N4_EXTRA_KEY);
        if (key == null || !key.matches(N4_VIDEO_ID)) {
            finish();
            return;
        }
        setContentView(R.layout.n4_activity_trailer);
        applySystemBarPadding(findViewById(R.id.n4_trailer_root));
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        hideSystemBars();

        n4Player = findViewById(R.id.n4_trailer_player);
        n4Progress = findViewById(R.id.n4_trailer_progress);
        n4Error = findViewById(R.id.n4_trailer_error);
        findViewById(R.id.n4_trailer_close).setOnClickListener(v -> finish());
        findViewById(R.id.n4_trailer_open_youtube).setOnClickListener(v -> {
            openOutside("https://www.youtube.com/watch?v=" + key);
            finish();
        });

        setUpPlayer(key);
    }

    @SuppressLint("SetJavaScriptEnabled") // Needed by YouTube's player; only our page loads here.
    private void setUpPlayer(@NonNull String key) {
        WebSettings settings = n4Player.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        n4Player.setBackgroundColor(Color.TRANSPARENT);
        n4Player.addJavascriptInterface(new N4Bridge(), "App");
        n4Player.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (!request.isForMainFrame()) {
                    return false;
                }
                // The YouTube logo and links in the player.
                if (request.hasGesture() && "https".equals(request.getUrl().getScheme())) {
                    openOutside(request.getUrl().toString());
                }
                return true;
            }

            @Override
            public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                finish();
                return true;
            }
        });

        // YouTube only plays embeds that say which app they're in, as https://<package name>.
        String origin = "https://" + getPackageName();
        n4Player.loadDataWithBaseURL(origin,
                N4_PAGE.replace("{id}", key).replace("{origin}", origin),
                "text/html", "utf-8", null);
        n4Player.postDelayed(n4Timeout, N4_LOAD_TIMEOUT_MS);
    }

    private void openOutside(@NonNull String url) {
        N4Navigator.openUrl(this, url, getString(R.string.n4_details_trailer));
    }

    private void showReady() {
        n4Player.removeCallbacks(n4Timeout);
        n4Progress.setVisibility(View.GONE);
        n4Error.setVisibility(View.GONE);
        n4Player.setVisibility(View.VISIBLE);
        if (!getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.RESUMED)) {
            pauseVideo(); // Finished loading after the user left the app.
        }
    }

    private void pauseVideo() {
        n4Player.evaluateJavascript(
                "if(window.player&&player.pauseVideo)player.pauseVideo();", null);
    }

    private void showError() {
        n4Player.removeCallbacks(n4Timeout);
        n4Progress.setVisibility(View.GONE);
        n4Player.setVisibility(View.INVISIBLE);
        n4Error.setVisibility(View.VISIBLE);
    }

    private void hideSystemBars() {
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        bars.hide(WindowInsetsCompat.Type.systemBars());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (n4Player != null) {
            n4Player.onResume();
        }
    }

    @Override
    protected void onPause() {
        if (n4Player != null) {
            pauseVideo();
            n4Player.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (n4Player != null) {
            n4Player.removeCallbacks(n4Timeout);
            ((ViewGroup) n4Player.getParent()).removeView(n4Player);
            n4Player.destroy();
            n4Player = null;
        }
        super.onDestroy();
    }

    /** Called by the page, on a background thread. */
    private final class N4Bridge {

        @JavascriptInterface
        public void onReady() {
            post(N4TrailerActivity.this::showReady);
        }

        @JavascriptInterface
        public void onError() {
            post(N4TrailerActivity.this::showError);
        }

        private void post(@NonNull Runnable action) {
            runOnUiThread(() -> {
                if (n4Player != null) {
                    action.run();
                }
            });
        }
    }
}
