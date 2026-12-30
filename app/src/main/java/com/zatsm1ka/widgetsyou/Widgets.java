package com.zatsm1ka.widgetsyou;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.widget.RemoteViews;

import java.util.Calendar;
import java.util.GregorianCalendar;

/** Builds the widgets and keeps them up to date. */
final class Widgets {
    private static final long TICK = 10 * 60 * 1000;

    private Widgets() {}

    static int[] ids(Context c, int kind) {
        return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, Providers.CLASSES[kind]));
    }

    static void updateAll(Context c) {
        for (int kind = 1; kind <= Kind.COUNT; kind++) update(c, kind);
        remember(c);
    }

    private static void remember(Context c) {
        Look.prefs(c).edit().putInt("lookHash", Look.hash(c)).putInt("lastDay", today()).apply();
    }

    static void update(Context c, int... kinds) {
        for (int kind : kinds) for (int id : ids(c, kind)) updateOne(c, kind, id);
    }

    static void updateOne(Context c, int kind, int id) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] size = size(c, kind, m.getAppWidgetOptions(id));
        try {
            m.updateAppWidget(id, build(c, kind, id, size[0], size[1]));
        } catch (RuntimeException e) {
            // A huge widget on a big screen can pass the memory limit for pictures: half the size still looks fine.
            m.updateAppWidget(id, build(c, kind, id, size[0] / 2, size[1] / 2));
        }
    }

    static int today() {
        Calendar k = new GregorianCalendar();
        return k.get(Calendar.YEAR) * 1000 + k.get(Calendar.DAY_OF_YEAR);
    }

    /** Every ten minutes while the screen is on: the phone is never woken up for it. */
    static void tick(Context c) {
        SharedPreferences p = Look.prefs(c);
        if (p.getInt("lookHash", 0) != Look.hash(c)) {
            updateAll(c);
        } else {
            update(c, Kind.RING, Kind.WAVE, Kind.STORAGE, Kind.RAM, Kind.TOGGLES, Kind.SUN);
            if (p.getInt("lastDay", 0) != today()) {
                update(c, Kind.CLOCK_DATE, Kind.DATE, Kind.MONTH, Kind.COUNTDOWN, Kind.YEAR, Kind.WEATHER, Kind.FORECAST, Kind.COUNTER);
                remember(c);
            }
        }
        schedule(c);
    }

    static boolean any(Context c, int... kinds) {
        for (int k : kinds) if (ids(c, k).length > 0) return true;
        return false;
    }

    static void schedule(Context c) {
        AlarmManager a = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        boolean any = false;
        for (int k = 1; k <= Kind.COUNT && !any; k++) any = ids(c, k).length > 0;
        PendingIntent tick = Actions.intent(c, Actions.TICK, 0, 0), midnight = Actions.intent(c, Actions.MIDNIGHT, 0, 0);
        if (!any) {
            a.cancel(tick);
            a.cancel(midnight);
            return;
        }
        a.setInexactRepeating(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + TICK, TICK, tick);
        Calendar k = new GregorianCalendar();
        k.add(Calendar.DAY_OF_MONTH, 1);
        k.set(Calendar.HOUR_OF_DAY, 0);
        k.set(Calendar.MINUTE, 0);
        k.set(Calendar.SECOND, 1);
        // Exact alarms need a permission from Android 12 on. A date is not worth asking for one.
        if (Build.VERSION.SDK_INT < 31) a.setExact(AlarmManager.RTC, k.getTimeInMillis(), midnight);
        else a.setWindow(AlarmManager.RTC, k.getTimeInMillis(), TICK, midnight);
    }

    /** Size in pixels, from what the launcher reports. */
    private static int[] size(Context c, int kind, Bundle o) {
        DisplayMetrics dm = c.getResources().getDisplayMetrics();
        boolean land = c.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        int w = o.getInt(land ? AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH : AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH);
        int h = o.getInt(land ? AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT : AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
        if (w <= 0) w = Kind.isWide(kind) ? 320 : 160;
        if (h <= 0) h = Math.round(w * Kind.SIZE[kind][1] / Kind.SIZE[kind][0]);
        return new int[]{Math.max(60, Math.round(w * dm.density)), Math.max(40, Math.round(h * dm.density))};
    }

    static Bitmap picture(Context c, int kind, int w, int h, Pal p, Data d, int alpha) {
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Art.draw(kind, new Canvas(b), w, h, p, d, alpha);
        return b;
    }

    /** A soft dark shadow under everything drawn: white text stays readable on a light wallpaper too. */
    static Bitmap shadow(Bitmap b, float r) {
        Paint blur = new Paint();
        blur.setMaskFilter(new BlurMaskFilter(Math.max(1, r), BlurMaskFilter.Blur.NORMAL));
        int[] at = new int[2];
        Bitmap a = b.extractAlpha(blur, at);
        Bitmap out = Bitmap.createBitmap(b.getWidth(), b.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas k = new Canvas(out);
        Paint dark = new Paint();
        dark.setColor(0x70000000);
        k.drawBitmap(a, at[0], at[1] + r * .2f, dark);
        k.drawBitmap(b, 0, 0, null);
        a.recycle();
        b.recycle();
        return out;
    }

    static RemoteViews build(Context c, int kind, int id, int w, int h) {
        boolean bare = Look.bare(c, kind);
        Pal p = bare ? Look.pal(c).bare() : Look.pal(c);
        int alpha = bare ? 0 : Look.alpha(c);
        float s = Art.scale(kind, w, h);
        Bitmap b = picture(c, kind, w, h, p, Load.data(c, kind, id), alpha);
        if (bare) b = shadow(b, 9 * s);
        RemoteViews v = new RemoteViews(c.getPackageName(), layout(kind, p, bare));
        v.setImageViewBitmap(R.id.img, b);
        switch (kind) {
            case Kind.DIGITAL: digital(v, p, s); break;
            case Kind.COOKIE: hands(v, p); break;
            case Kind.CLOCK_DATE: clockDate(c, v, p, s, id); break;
            case Kind.WORLD: world(c, v, p, s, id); break;
            case Kind.TODO:
                v.setViewPadding(R.id.area, 0, Math.round(14 * s), 0, Math.round(14 * s));
                int[] rows = {R.id.a1, R.id.a2, R.id.a3, R.id.a4};
                for (int i = 0; i < 4; i++) v.setOnClickPendingIntent(rows[i], Actions.intent(c, Actions.TODO + i, kind, id));
                break;
            case Kind.TOGGLES: toggles(c, v); break;
            case Kind.PLAYER: {
                // The touch areas lie exactly on the drawn buttons, see Art.player
                float[] r = Art.playerButtons(w / s, h / s);
                v.setViewPadding(R.id.area, Math.round(r[0] * s), Math.round(r[1] * s), Math.round(w - r[2] * s), Math.round(Math.max(0, h - r[3] * s)));
                v.setOnClickPendingIntent(R.id.a1, Actions.intent(c, Actions.PREV, kind, id));
                v.setOnClickPendingIntent(R.id.a2, Actions.intent(c, Actions.PLAY, kind, id));
                v.setOnClickPendingIntent(R.id.a3, Actions.intent(c, Actions.NEXT, kind, id));
                break;
            }
            case Kind.COUNTER: v.setOnClickPendingIntent(R.id.a1, edit(c, kind, id)); break;
            case Kind.SEARCH:
                v.setViewPadding(R.id.area, Math.max(0, w - h), 0, 0, 0);
                v.setOnClickPendingIntent(R.id.a1, OpenActivity.intent(c, OpenActivity.VOICE));
                break;
            default: break;
        }
        PendingIntent tap = tap(c, kind, id);
        if (tap != null) v.setOnClickPendingIntent(R.id.root, tap);
        return v;
    }

    private static int layout(int kind, Pal p, boolean bare) {
        switch (kind) {
            case Kind.DIGITAL: return bare ? R.layout.w_digital_bare : R.layout.w_digital;
            case Kind.COOKIE: return p.dark ? R.layout.w_analog_light : R.layout.w_analog;
            case Kind.CLOCK_DATE: return bare ? R.layout.w_clock_date_bare : R.layout.w_clock_date;
            case Kind.WORLD: return bare ? R.layout.w_world_bare : R.layout.w_world;
            case Kind.TODO: return R.layout.w_todo;
            case Kind.TOGGLES: return R.layout.w_toggles;
            case Kind.PLAYER: return R.layout.w_player;
            case Kind.SEARCH: return R.layout.w_search;
            case Kind.COUNTER: return R.layout.w_counter;
            default: return R.layout.w_image;
        }
    }

    private static PendingIntent tap(Context c, int kind, int id) {
        switch (kind) {
            case Kind.DIGITAL: case Kind.COOKIE: case Kind.CLOCK_DATE:
                return OpenActivity.intent(c, OpenActivity.CLOCK);
            case Kind.DATE: case Kind.MONTH: case Kind.YEAR:
                return OpenActivity.intent(c, OpenActivity.CALENDAR);
            case Kind.STORAGE: return OpenActivity.intent(c, OpenActivity.STORAGE);
            case Kind.RING: case Kind.WAVE: case Kind.RAM: return Actions.intent(c, Actions.TICK, kind, id);
            case Kind.WEATHER: case Kind.FORECAST: case Kind.SUN:
                return Look.prefs(c).getString("city", "").length() == 0 ? edit(c, kind, id) : Actions.intent(c, Actions.WEATHER, kind, id);
            case Kind.PLAYER: {
                PendingIntent player = MediaService.open();
                return player != null ? player : edit(c, kind, id);
            }
            case Kind.SEARCH: return OpenActivity.intent(c, OpenActivity.SEARCH);
            case Kind.COUNTER: return Actions.intent(c, Actions.COUNT, kind, id);
            case Kind.TOGGLES: return null;
            default: return edit(c, kind, id);
        }
    }

    static PendingIntent edit(Context c, int kind, int id) {
        Intent i = new Intent(c, EditActivity.class).putExtra("kind", kind).putExtra("id", id).setData(Uri.parse("widgetsyou:edit/" + kind + "/" + id));
        return PendingIntent.getActivity(c, 0, i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    // --- Live clocks: Android itself keeps the time in them, the app does not work every minute

    private static void format(RemoteViews v, int view, CharSequence h12, CharSequence h24) {
        v.setCharSequence(view, "setFormat12Hour", h12);
        v.setCharSequence(view, "setFormat24Hour", h24);
    }

    private static void size(RemoteViews v, int view, float px) { v.setTextViewTextSize(view, TypedValue.COMPLEX_UNIT_PX, px); }

    private static CharSequence paint(String s, int to, Object... spans) {
        SpannableString t = new SpannableString(s);
        for (Object o : spans) t.setSpan(o, 0, to, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return t;
    }

    private static void digital(RemoteViews v, Pal p, float s) {
        format(v, R.id.clock, paint("hh\nmm", 2, new ForegroundColorSpan(p.primary)), paint("HH\nmm", 2, new ForegroundColorSpan(p.primary)));
        v.setTextColor(R.id.clock, p.text);
        size(v, R.id.clock, 178 * s);
    }

    private static void clockDate(Context c, RemoteViews v, Pal p, float s, int id) {
        v.setViewPadding(R.id.area, Math.round(44 * s), 0, Math.round(44 * s), 0);
        format(v, R.id.clock, "h:mm", "HH:mm");
        v.setTextColor(R.id.clock, p.primary);
        size(v, R.id.clock, 124 * s);
        // Plain text, not a clock: a clock would name the day in the language of the phone, unlike the other widgets.
        Data d = Load.data(c, Kind.CLOCK_DATE, id);
        CharSequence date = paint(d.weekdayName + "\n" + d.day + " " + d.monthOf, d.weekdayName.length(), new ForegroundColorSpan(p.text), new RelativeSizeSpan(1.16f), new StyleSpan(Typeface.BOLD));
        v.setTextViewText(R.id.date, date);
        v.setTextColor(R.id.date, p.text2);
        size(v, R.id.date, 36 * s);
    }

    private static void world(Context c, RemoteViews v, Pal p, float s, int id) {
        int[] rows = {R.id.a1, R.id.a2, R.id.a3}, names = {R.id.n1, R.id.n2, R.id.n3}, clocks = {R.id.t1, R.id.t2, R.id.t3};
        v.setViewPadding(R.id.area, Math.round(20 * s), Math.round(14 * s), Math.round(20 * s), Math.round(14 * s));
        for (int i = 0; i < 3; i++) {
            int city = Cities.row(c, id, i), color = i == 0 ? p.onPrimary : p.text;
            v.setViewPadding(rows[i], Math.round(28 * s), 0, Math.round(28 * s), 0);
            v.setTextViewText(names[i], Cities.name(city));
            v.setTextColor(names[i], color);
            size(v, names[i], 32 * s);
            format(v, clocks[i], "h:mm", "HH:mm");
            v.setString(clocks[i], "setTimeZone", Cities.ZONES[city]);
            v.setTextColor(clocks[i], color);
            size(v, clocks[i], 46 * s);
        }
    }

    /** From Android 12 on the hands take the exact colors; before that they are dark or light. */
    private static void hands(RemoteViews v, Pal p) {
        if (Build.VERSION.SDK_INT < 31) return;
        v.setIcon(R.id.clock, "setHourHand", hand(p.primary, 30, 82));
        v.setIcon(R.id.clock, "setMinuteHand", hand(p.onPrimaryC, 18, 118));
    }

    /** 400 dp high, like the invisible dial: AnalogClock turns a hand around the middle of its picture. */
    private static Icon hand(int color, float width, float length) {
        Bitmap b = Bitmap.createBitmap(80, 800, Bitmap.Config.ARGB_8888);
        b.setDensity(DisplayMetrics.DENSITY_XHIGH);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(color);
        new Canvas(b).drawRoundRect(new RectF(40 - width, 400 - 2 * length, 40 + width, 400 + width), width, width, paint);
        return Icon.createWithBitmap(b);
    }

    private static void toggles(Context c, RemoteViews v) {
        boolean panels = Build.VERSION.SDK_INT >= 29;
        v.setOnClickPendingIntent(R.id.a1, Actions.intent(c, Actions.TORCH, 0, 0));
        // Since Android 10 only the system may switch Wi-Fi, since 13 Bluetooth too: the button opens its panel.
        v.setOnClickPendingIntent(R.id.a2, panels ? OpenActivity.intent(c, OpenActivity.WIFI) : Actions.intent(c, Actions.WIFI, 0, 0));
        v.setOnClickPendingIntent(R.id.a3, Build.VERSION.SDK_INT >= 31 ? OpenActivity.intent(c, OpenActivity.BLUETOOTH) : Actions.intent(c, Actions.BLUETOOTH, 0, 0));
        v.setOnClickPendingIntent(R.id.a4, Actions.intent(c, Actions.VOLUME, 0, 0));
    }
}
