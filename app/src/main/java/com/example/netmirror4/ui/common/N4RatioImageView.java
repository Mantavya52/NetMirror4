package com.example.netmirror4.ui.common;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatImageView;

/** Image that fills its width and keeps a 2:3 poster shape (grid cards). */
public class N4RatioImageView extends AppCompatImageView {

    private static final float N4_HEIGHT_PER_WIDTH = 1.5f;

    public N4RatioImageView(@NonNull Context context) {
        super(context);
    }

    public N4RatioImageView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public N4RatioImageView(@NonNull Context context, @Nullable AttributeSet attrs,
                          int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = Math.round(width * N4_HEIGHT_PER_WIDTH);
        setMeasuredDimension(width, height);
    }
}
