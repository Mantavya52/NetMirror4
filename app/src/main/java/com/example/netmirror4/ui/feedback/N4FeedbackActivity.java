package com.example.netmirror4.ui.feedback;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.example.netmirror4.R;
import com.example.netmirror4.data.local.N4UserPreferences;
import com.example.netmirror4.ui.base.N4BaseActivity;
import com.example.netmirror4.ui.common.N4ToolbarController;

/**
 * Send Feedback. Name and email start from Settings > Account. For now Submit only confirms
 * with a short message and clears the form (nothing is sent anywhere yet).
 */
public class N4FeedbackActivity extends N4BaseActivity {

    private static final float N4_DISABLED_ALPHA = 0.4f;

    private EditText n4Name;
    private EditText n4Email;
    private EditText n4Feedback;
    private TextView n4Helper;
    private TextView n4Submit;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.n4_activity_feedback);
        applySystemBarPadding(findViewById(R.id.n4_feedback_root));
        new N4ToolbarController(findViewById(R.id.n4_feedback_toolbar))
                .setTitle(R.string.n4_feedback_title)
                .setNavigation(R.drawable.n4_ic_back, R.string.n4_action_back, v -> finish());

        n4Name = findViewById(R.id.n4_feedback_name);
        n4Email = findViewById(R.id.n4_feedback_email);
        n4Feedback = findViewById(R.id.n4_feedback_text);
        n4Helper = findViewById(R.id.n4_feedback_helper);
        n4Submit = findViewById(R.id.n4_feedback_submit);

        if (savedInstanceState == null) {
            N4UserPreferences prefs = N4UserPreferences.getInstance();
            n4Name.setText(prefs.getFullName());
            n4Email.setText(prefs.getEmail());
        }

        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                validate();
            }
        };
        n4Name.addTextChangedListener(watcher);
        n4Email.addTextChangedListener(watcher);
        n4Feedback.addTextChangedListener(watcher);
        n4Submit.setOnClickListener(v -> submit());
        validate();
    }

    /** Submit is dim and the hint says what's missing until every field is filled in. */
    private void validate() {
        boolean complete = !text(n4Name).isEmpty() && !text(n4Email).isEmpty()
                && !text(n4Feedback).isEmpty();
        boolean emailValid = Patterns.EMAIL_ADDRESS.matcher(text(n4Email)).matches();
        boolean valid = complete && emailValid;
        n4Submit.setEnabled(valid);
        n4Submit.setAlpha(valid ? 1f : N4_DISABLED_ALPHA);
        n4Helper.setVisibility(valid ? View.INVISIBLE : View.VISIBLE);
        n4Helper.setText(complete ? R.string.n4_feedback_invalid_email : R.string.n4_feedback_incomplete);
    }

    private void submit() {
        Toast.makeText(this, R.string.n4_feedback_sent, Toast.LENGTH_SHORT).show();
        n4Name.setText(null);
        n4Email.setText(null);
        n4Feedback.setText(null);
        n4Feedback.clearFocus();
        validate();
    }

    private static String text(EditText field) {
        return field.getText().toString().trim();
    }
}
