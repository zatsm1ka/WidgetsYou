package com.zatsm1ka.widgetsyou;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Small set of Material You parts for the app's own screens. */
final class Ui {
    final Activity a;
    final Pal p;
    final float dp;

    Ui(Activity a) {
        this.a = a;
        p = Look.pal(a);
        dp = a.getResources().getDisplayMetrics().density;
    }

    int px(float v) { return Math.round(v * dp); }

    /** Page behind the cards: a step darker than the cards, so they are always visible. */
    int page() {
        double[] l = Tone.lch(p.card);
        return Tone.of(p.dark ? Math.max(4, l[0] - 13) : Math.min(94, Math.max(l[0] - 5, 0)), l[1] + (p.dark ? 0 : 3), l[2]);
    }

    int onPage() { return Tone.lch(page())[0] < 55 ? 0xFFF2F0F4 : 0xFF1B1A1F; }

    LinearLayout screen(boolean scroll, ViewGroup[] outer) {
        a.getWindow().setStatusBarColor(page());
        a.getWindow().setNavigationBarColor(Build.VERSION.SDK_INT >= 26 || p.dark ? page() : 0xFF000000);
        boolean light = Tone.lch(page())[0] >= 55;
        a.getWindow().getDecorView().setSystemUiVisibility(light ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | (Build.VERSION.SDK_INT >= 26 ? 0x10 : 0) : 0);
        LinearLayout root = column();
        root.setBackgroundColor(page());
        root.setFitsSystemWindows(true);
        LinearLayout body = column();
        body.setPadding(px(16), px(4), px(16), px(28));
        if (scroll) {
            ScrollView s = new ScrollView(a);
            s.setVerticalScrollBarEnabled(false);
            s.addView(body);
            root.addView(s, new LinearLayout.LayoutParams(-1, 0, 1));
        } else {
            root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));
        }
        outer[0] = root;
        return body;
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    LinearLayout row() {
        LinearLayout l = new LinearLayout(a);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    LinearLayout card(LinearLayout to) {
        LinearLayout l = column();
        l.setPadding(px(18), px(16), px(18), px(18));
        l.setBackground(shape(p.card, 26));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = px(12);
        to.addView(l, lp);
        return l;
    }

    TextView text(String s, float size, int color, boolean bold) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(bold ? Typeface.create("sans-serif", Typeface.BOLD) : Typeface.create("sans-serif", Typeface.NORMAL));
        t.setLineSpacing(0, 1.12f);
        return t;
    }

    TextView title(String s) {
        TextView t = text(s, 28, onPage(), true);
        t.setPadding(px(4), px(18), px(4), px(8));
        return t;
    }

    TextView section(LinearLayout card, String s) {
        TextView t = text(s, 18, p.text, true);
        t.setPadding(0, 0, 0, px(8));
        card.addView(t);
        return t;
    }

    TextView hint(LinearLayout to, String s) {
        TextView t = text(s, 14, p.text2, false);
        t.setPadding(0, px(8), 0, 0);
        to.addView(t);
        return t;
    }

    GradientDrawable shape(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(px(radius));
        return d;
    }

    private Drawable touch(int color, float radius, int on) {
        return new RippleDrawable(ColorStateList.valueOf(Art.fade(on, 45)), shape(color, radius), shape(0xFFFFFFFF, radius));
    }

    TextView button(String s, boolean main, View.OnClickListener click) {
        int on = main ? p.onPrimary : p.onSecond;
        TextView t = text(s, 16, on, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(px(20), px(14), px(20), px(14));
        t.setMinHeight(px(48));
        t.setBackground(touch(main ? p.primary : p.second, 26, on));
        t.setOnClickListener(click);
        return t;
    }

    TextView chip(String s, boolean on, View.OnClickListener click) {
        int color = on ? p.onPrimary : p.text;
        TextView t = text(s, 14.5f, color, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(px(12), px(10), px(12), px(10));
        t.setMinHeight(px(48));
        t.setBackground(touch(on ? p.primary : p.card2, on ? 16 : 24, color));
        t.setOnClickListener(click);
        t.setSelected(on);
        return t;
    }

    /** Equal chips in one line. */
    void chips(LinearLayout to, String[] names, int selected, final Pick pick) {
        LinearLayout r = row();
        for (int i = 0; i < names.length; i++) {
            final int n = i;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1);
            if (i > 0) lp.leftMargin = px(8);
            r.addView(chip(names[i], i == selected, new View.OnClickListener() {
                @Override
                public void onClick(View v) { pick.pick(n); }
            }), lp);
        }
        to.addView(r);
    }

    interface Pick { void pick(int n); }

    EditText field(String hint, String value, int lines) {
        EditText e = new EditText(a);
        e.setText(value);
        e.setHint(hint);
        e.setTextSize(17);
        e.setTextColor(p.text);
        e.setHintTextColor(p.text2);
        e.setBackground(shape(p.card2, 18));
        e.setPadding(px(16), px(14), px(16), px(14));
        e.setMinLines(lines);
        e.setGravity(lines > 1 ? Gravity.TOP : Gravity.CENTER_VERTICAL);
        if (lines == 1) e.setSingleLine();
        return e;
    }

    static LinearLayout.LayoutParams gap(int px) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = px;
        return lp;
    }

    /** One of the drawn icons as a view. */
    static final class IconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String icon;
        private final int color;

        IconView(Context c, String icon, int color) {
            super(c);
            this.icon = icon;
            this.color = color;
        }

        @Override
        protected void onDraw(Canvas c) {
            float s = Math.min(getWidth(), getHeight());
            Art.icon(c, paint, icon, (getWidth() - s) / 2, (getHeight() - s) / 2, s, color);
        }
    }

    static Drawable none() { return new ColorDrawable(0); }
}
