package com.zatsm1ka.widgetsyou;

import android.app.WallpaperManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Build;

/** The chosen colors. */
final class Look {
    static final int SYSTEM = 0, WALLPAPER = 1, CUSTOM = 2;
    static final int AUTO = 0, LIGHT = 1, DARK = 2;
    static final int[] PRESETS = {0xFF6B4EA2, 0xFF3F5FBF, 0xFF00658C, 0xFF006A60, 0xFF2E7D4F, 0xFF6A7A1E,
            0xFFB08800, 0xFFC25E1A, 0xFFB3261E, 0xFFB8336A, 0xFF8A5A44, 0xFF6E6E73};

    private Look() {}

    static SharedPreferences prefs(Context c) {
        L.use(c);
        return c.getSharedPreferences("widgetsyou", Context.MODE_PRIVATE);
    }

    static boolean hasSystem() { return Build.VERSION.SDK_INT >= 31 && Resources.getSystem().getIdentifier("system_accent1_500", "color", "android") != 0; }

    static boolean hasWallpaper() { return Build.VERSION.SDK_INT >= 27; }

    static int source(Context c) {
        int s = prefs(c).getInt("source", hasSystem() ? SYSTEM : hasWallpaper() ? WALLPAPER : CUSTOM);
        return s == SYSTEM && !hasSystem() || s == WALLPAPER && !hasWallpaper() ? CUSTOM : s;
    }

    static int accent(Context c) { return prefs(c).getInt("accent", PRESETS[0]); }

    /** 0 is automatic. */
    static int cards(Context c) { return prefs(c).getInt("cards", 0); }

    static int extra(Context c) { return prefs(c).getInt("extra", 0); }

    /** Opacity of the cards, 0..255. */
    static int alpha(Context c) { return prefs(c).getInt("alpha", 255); }

    /** Widgets whose card may go away: text and small parts on a card, nothing shaped as the widget itself. */
    static final int[] BARE = {Kind.DIGITAL, Kind.CLOCK_DATE, Kind.WORLD, Kind.MONTH, Kind.YEAR, Kind.STORAGE, Kind.RAM,
            Kind.WEATHER, Kind.FORECAST, Kind.SUN, Kind.TODO, Kind.COUNTER};
    static final String[] BARE_NAMES = {"Часы", "Часы с датой", "Мировое время", "Месяц", "Год", "Память", "Оперативка",
            "Погода", "Прогноз", "Восход и закат", "Дела", "Счётчик"};

    /** No card under this kind of widget: its text lies on the wallpaper. */
    static boolean bare(Context c, int kind) {
        for (int k : BARE) if (k == kind) return prefs(c).getBoolean("bare_" + kind, false);
        return false;
    }

    static int mode(Context c) { return prefs(c).getInt("mode", AUTO); }

    static boolean dark(Context c) {
        int m = mode(c);
        if (m != AUTO) return m == DARK;
        return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    static Pal pal(Context c) {
        boolean dark = dark(c);
        int source = source(c), cards = cards(c), extra = extra(c);
        if (source == SYSTEM) {
            Pal p = system(c, dark, extra);
            if (cards != 0) p.cards(cards);
            return p;
        }
        int accent = source == WALLPAPER ? wallpaper(c) : accent(c);
        return Pal.of(accent, cards, extra, dark);
    }

    /** The palette Android 12+ makes from the wallpaper, or the one chosen in the ROM's own settings. */
    private static Pal system(Context c, boolean dark, int extra) {
        Pal p = Pal.of(sys(c, "accent1_600"), 0, extra, dark);
        p.primary = sys(c, dark ? "accent1_200" : "accent1_600");
        p.onPrimary = sys(c, dark ? "accent1_800" : "accent1_0");
        p.primaryC = sys(c, dark ? "accent1_700" : "accent1_100");
        p.onPrimaryC = sys(c, dark ? "accent1_100" : "accent1_900");
        p.second = sys(c, dark ? "accent2_700" : "accent2_100");
        p.onSecond = sys(c, dark ? "accent2_100" : "accent2_900");
        if (extra == 0) {
            p.third = sys(c, dark ? "accent3_700" : "accent3_100");
            p.onThird = sys(c, dark ? "accent3_100" : "accent3_900");
        }
        p.card = sys(c, dark ? "neutral1_800" : "neutral1_10");
        p.card2 = sys(c, dark ? "neutral2_700" : "neutral2_100");
        p.text = sys(c, dark ? "neutral1_100" : "neutral1_900");
        p.text2 = sys(c, dark ? "neutral2_200" : "neutral2_700");
        return p;
    }

    /**
     * The app's own resources, not Resources.getSystem(): only they see the colors Android made from the
     * current wallpaper. The system resources keep the colors from when the phone was switched on.
     */
    private static int sys(Context c, String name) {
        Resources r = c.getResources();
        int id = r.getIdentifier("system_" + name, "color", "android");
        return id == 0 ? PRESETS[0] : r.getColor(id, null);
    }

    /** The most colorful of the three main wallpaper colors, Android 8.1+. No permission is needed for it. */
    private static int wallpaper(Context c) {
        int best = 0;
        double chroma = -1;
        try {
            Object colors = WallpaperManager.class.getMethod("getWallpaperColors", int.class).invoke(WallpaperManager.getInstance(c), 1);
            for (String get : new String[]{"getPrimaryColor", "getSecondaryColor", "getTertiaryColor"}) {
                Object color = colors == null ? null : colors.getClass().getMethod(get).invoke(colors);
                if (color == null) continue;
                int v = (Integer) Color.class.getMethod("toArgb").invoke(color);
                double k = Tone.lch(v)[1] + (get.startsWith("getP") ? 12 : 0);
                if (k > chroma) {
                    chroma = k;
                    best = v;
                }
            }
        } catch (Exception ignored) {
            // no wallpaper colors: a live wallpaper may not report them
        }
        return best == 0 ? accent(c) : best;
    }

    /** Changes when any color on the widgets has to change. */
    static int hash(Context c) {
        Pal p = pal(c);
        int h = alpha(c);
        for (int v : new int[]{p.card, p.card2, p.primary, p.primaryC, p.second, p.third, p.text}) h = h * 31 + v;
        return h;
    }
}
