package com.example.netmirror4.ui.common;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.netmirror4.R;

/**
 * Draws a glowing dashed outline ("neon" style) used in the onboarding and empty-state art.
 * <ul>
 *     <li>{@code rect}: rounded rectangle around the view bounds</li>
 *     <li>{@code cornerLeft}: L-shape – down the left edge, then right along the bottom</li>
 *     <li>{@code cornerRight}: mirrored L-shape – down the right edge, then left along the bottom</li>
 * </ul>
 */
public class N4NeonDashedView extends View {

    private static final int N4_SHAPE_RECT = 0;
    private static final int N4_SHAPE_CORNER_LEFT = 1;
    private static final int N4_SHAPE_CORNER_RIGHT = 2;

    private final Paint n4LinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint n4GlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path n4Path = new Path();
    private final RectF n4Rect = new RectF();

    private int n4Shape;
    private float n4CornerRadius;
    private float n4GlowRadius;

    public N4NeonDashedView(@NonNull Context context) {
        this(context, null);
    }

    public N4NeonDashedView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);

        TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.N4NeonDashedView);
        int color = a.getColor(R.styleable.N4NeonDashedView_n4NeonColor,
                ContextCompat.getColor(context, R.color.n4_accent_orange));
        float stroke = a.getDimension(R.styleable.N4NeonDashedView_n4NeonStrokeWidth,
                getResources().getDimension(R.dimen.n4_neon_stroke));
        float dash = a.getDimension(R.styleable.N4NeonDashedView_n4NeonDashLength,
                getResources().getDimension(R.dimen.n4_neon_dash));
        float gap = a.getDimension(R.styleable.N4NeonDashedView_n4NeonGapLength,
                getResources().getDimension(R.dimen.n4_neon_gap));
        n4GlowRadius = a.getDimension(R.styleable.N4NeonDashedView_n4NeonGlowRadius,
                getResources().getDimension(R.dimen.n4_neon_glow));
        n4CornerRadius = a.getDimension(R.styleable.N4NeonDashedView_n4NeonCornerRadius,
                getResources().getDimension(R.dimen.n4_radius_m));
        n4Shape = a.getInt(R.styleable.N4NeonDashedView_n4NeonShape, N4_SHAPE_RECT);
        a.recycle();

        DashPathEffect dashEffect = new DashPathEffect(new float[]{dash, gap}, 0);
        n4LinePaint.setStyle(Paint.Style.STROKE);
        n4LinePaint.setStrokeWidth(stroke);
        n4LinePaint.setColor(color);
        n4LinePaint.setPathEffect(dashEffect);
        n4LinePaint.setStrokeCap(Paint.Cap.ROUND);

        // Wider, blurred copy of the line drawn underneath creates the glow.
        n4GlowPaint.set(n4LinePaint);
        n4GlowPaint.setStrokeWidth(stroke * 2.2f);
        n4GlowPaint.setAlpha(140);
        if (n4GlowRadius > 0) {
            n4GlowPaint.setMaskFilter(new BlurMaskFilter(n4GlowRadius, BlurMaskFilter.Blur.NORMAL));
            // BlurMaskFilter is only supported with software rendering.
            setLayerType(LAYER_TYPE_SOFTWARE, null);
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        buildPath(w, h);
    }

    private void buildPath(int w, int h) {
        // Keep the line (and its glow) fully inside the view.
        float inset = n4LinePaint.getStrokeWidth() / 2f + n4GlowRadius;
        float left = inset;
        float top = inset;
        float right = w - inset;
        float bottom = h - inset;

        n4Path.reset();
        switch (n4Shape) {
            case N4_SHAPE_CORNER_LEFT:
                n4Path.moveTo(left, top);
                n4Path.lineTo(left, bottom - n4CornerRadius);
                n4Path.quadTo(left, bottom, left + n4CornerRadius, bottom);
                n4Path.lineTo(right, bottom);
                break;
            case N4_SHAPE_CORNER_RIGHT:
                n4Path.moveTo(right, top);
                n4Path.lineTo(right, bottom - n4CornerRadius);
                n4Path.quadTo(right, bottom, right - n4CornerRadius, bottom);
                n4Path.lineTo(left, bottom);
                break;
            case N4_SHAPE_RECT:
            default:
                n4Rect.set(left, top, right, bottom);
                n4Path.addRoundRect(n4Rect, n4CornerRadius, n4CornerRadius, Path.Direction.CW);
                break;
        }
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (n4GlowRadius > 0) {
            canvas.drawPath(n4Path, n4GlowPaint);
        }
        canvas.drawPath(n4Path, n4LinePaint);
    }
}
