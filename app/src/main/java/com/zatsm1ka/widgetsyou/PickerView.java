package com.zatsm1ka.widgetsyou;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

/** Color field (saturation and brightness) with a hue strip under it. */
final class PickerView extends View {
    interface Listener {
        /** @param done false while the finger is still moving */
        void color(int color, boolean done);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF field = new RectF(), strip = new RectF();
    private final float[] hsv = new float[3];
    private final float dp;
    private final Listener listener;
    private boolean onStrip;

    PickerView(Context c, int color, Listener listener) {
        super(c);
        this.listener = listener;
        dp = c.getResources().getDisplayMetrics().density;
        Color.colorToHSV(color, hsv);
        setContentDescription(L.t("Выбор цвета"));
    }

    void set(int color) {
        Color.colorToHSV(color, hsv);
        invalidate();
    }

    @Override
    protected void onMeasure(int w, int h) { setMeasuredDimension(MeasureSpec.getSize(w), Math.round(252 * dp)); }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        field.set(0, 0, w, h - 52 * dp);
        strip.set(0, h - 36 * dp, w, h);
    }

    @Override
    protected void onDraw(Canvas c) {
        float r = 18 * dp;
        int hue = Color.HSVToColor(new float[]{hsv[0], 1, 1});
        paint.setShader(new LinearGradient(field.left, 0, field.right, 0, 0xFFFFFFFF, hue, Shader.TileMode.CLAMP));
        c.drawRoundRect(field, r, r, paint);
        paint.setShader(new LinearGradient(0, field.top, 0, field.bottom, 0x00000000, 0xFF000000, Shader.TileMode.CLAMP));
        c.drawRoundRect(field, r, r, paint);
        int[] rainbow = new int[7];
        for (int i = 0; i < 7; i++) rainbow[i] = Color.HSVToColor(new float[]{i * 60 % 360, 1, 1});
        paint.setShader(new LinearGradient(strip.left + r, 0, strip.right - r, 0, rainbow, null, Shader.TileMode.CLAMP));
        c.drawRoundRect(strip, r, r, paint);
        paint.setShader(null);
        knob(c, hsv[1] * field.width(), (1 - hsv[2]) * field.height(), Color.HSVToColor(hsv));
        knob(c, strip.left + r + hsv[0] / 360 * (strip.width() - 2 * r), strip.centerY(), hue);
    }

    private void knob(Canvas c, float x, float y, int color) {
        float r = 13 * dp;
        x = Math.max(r, Math.min(getWidth() - r, x));
        y = Math.max(r, Math.min(getHeight() - r, y));
        paint.setColor(0x55000000);
        c.drawCircle(x, y, r + dp, paint);
        paint.setColor(0xFFFFFFFF);
        c.drawCircle(x, y, r, paint);
        paint.setColor(color);
        c.drawCircle(x, y, r - 3 * dp, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            onStrip = e.getY() > field.bottom + 8 * dp;
            getParent().requestDisallowInterceptTouchEvent(true);
        }
        float r = 18 * dp;
        if (onStrip) {
            hsv[0] = 359.9f * limit((e.getX() - r) / (strip.width() - 2 * r));
        } else {
            hsv[1] = limit(e.getX() / field.width());
            hsv[2] = 1 - limit(e.getY() / field.height());
        }
        invalidate();
        listener.color(Color.HSVToColor(hsv), action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL);
        return true;
    }

    private static float limit(float v) { return Math.max(0, Math.min(1, v)); }
}
