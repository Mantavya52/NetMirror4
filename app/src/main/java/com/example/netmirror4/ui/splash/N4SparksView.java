package com.example.netmirror4.ui.splash;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import com.example.netmirror4.R;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Brand-coloured sparks and a soft glow that follows the finger. Redraws only while something
 * moves, and draws no sparks when the user turned animations off.
 */
public class N4SparksView extends View {

    private static final int N4_BURST_SIZE = 26;
    private static final int N4_MAX_SPARKS = 160;
    private static final float N4_LIFE_SECONDS = 0.9f;
    /** Longest step per frame, so a dropped frame doesn't make sparks jump. */
    private static final float N4_MAX_STEP_SECONDS = 0.05f;
    /** Share of the remaining way the glow moves per frame. */
    private static final float N4_GLOW_EASING = 0.15f;
    private static final int N4_GLOW_ALPHA = 70;

    private static final class N4Spark {
        float n4X;
        float n4Y;
        float n4SpeedX;
        float n4SpeedY;
        float n4Radius;
        float n4Life = N4_LIFE_SECONDS;
        int n4Color;
    }

    private final List<N4Spark> n4Sparks = new ArrayList<>();
    private final Random n4Random = new Random();
    private final Paint n4SparkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint n4GlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int[] n4Colors;
    private final float n4SparkRadius;
    private final float n4SparkSpeed;
    private final float n4GlowRadius;

    private float n4GlowX;
    private float n4GlowY;
    private float n4GlowTargetX;
    private float n4GlowTargetY;
    private long n4LastFrame;

    public N4SparksView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        int magenta = ContextCompat.getColor(context, R.color.n4_brand_magenta);
        n4Colors = new int[]{magenta, ContextCompat.getColor(context, R.color.n4_brand_orange),
                ContextCompat.getColor(context, R.color.n4_brand_yellow)};
        n4SparkRadius = getResources().getDimension(R.dimen.n4_splash_spark_radius);
        n4SparkSpeed = getResources().getDimension(R.dimen.n4_splash_spark_speed);
        n4GlowRadius = getResources().getDimension(R.dimen.n4_splash_glow_radius);
        n4GlowPaint.setShader(new RadialGradient(0f, 0f, n4GlowRadius,
                ColorUtils.setAlphaComponent(magenta, N4_GLOW_ALPHA),
                ColorUtils.setAlphaComponent(magenta, 0), Shader.TileMode.CLAMP));
    }

    /** A ring of sparks flying out of a point. */
    public void burst(float x, float y) {
        add(x, y, N4_BURST_SIZE, 1f);
    }

    /** A few slow sparks behind a moving finger. */
    public void trail(float x, float y) {
        add(x, y, 2, 0.35f);
    }

    private void add(float x, float y, int count, float speedShare) {
        n4GlowTargetX = x;
        n4GlowTargetY = y;
        if (ValueAnimator.areAnimatorsEnabled()) {
            for (int i = 0; i < count && n4Sparks.size() < N4_MAX_SPARKS; i++) {
                double angle = n4Random.nextDouble() * 2 * Math.PI;
                float speed = n4SparkSpeed * speedShare * (0.3f + 0.7f * n4Random.nextFloat());
                N4Spark spark = new N4Spark();
                spark.n4X = x;
                spark.n4Y = y;
                spark.n4SpeedX = (float) Math.cos(angle) * speed;
                spark.n4SpeedY = (float) Math.sin(angle) * speed;
                spark.n4Radius = n4SparkRadius * (0.4f + 0.6f * n4Random.nextFloat());
                spark.n4Color = n4Colors[n4Random.nextInt(n4Colors.length)];
                n4Sparks.add(spark);
            }
        } else {
            n4GlowX = x;
            n4GlowY = y;
        }
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        n4GlowX = n4GlowTargetX = width / 2f;
        n4GlowY = n4GlowTargetY = height / 2f;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        long now = SystemClock.uptimeMillis();
        float step = Math.min((now - n4LastFrame) / 1000f, N4_MAX_STEP_SECONDS);
        n4LastFrame = now;

        n4GlowX += (n4GlowTargetX - n4GlowX) * N4_GLOW_EASING;
        n4GlowY += (n4GlowTargetY - n4GlowY) * N4_GLOW_EASING;
        canvas.save();
        canvas.translate(n4GlowX, n4GlowY);
        canvas.drawCircle(0f, 0f, n4GlowRadius, n4GlowPaint);
        canvas.restore();

        for (Iterator<N4Spark> iterator = n4Sparks.iterator(); iterator.hasNext(); ) {
            N4Spark spark = iterator.next();
            spark.n4Life -= step;
            if (spark.n4Life <= 0f) {
                iterator.remove();
                continue;
            }
            spark.n4X += spark.n4SpeedX * step;
            spark.n4Y += spark.n4SpeedY * step;
            float left = spark.n4Life / N4_LIFE_SECONDS;
            n4SparkPaint.setColor(ColorUtils.setAlphaComponent(spark.n4Color, Math.round(255 * left)));
            canvas.drawCircle(spark.n4X, spark.n4Y, spark.n4Radius * (0.5f + 0.5f * left), n4SparkPaint);
        }

        boolean glowMoving = Math.hypot(n4GlowTargetX - n4GlowX, n4GlowTargetY - n4GlowY) > 1;
        if (!n4Sparks.isEmpty() || glowMoving) {
            postInvalidateOnAnimation();
        }
    }
}
