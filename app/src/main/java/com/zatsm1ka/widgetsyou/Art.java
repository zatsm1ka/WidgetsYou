package com.zatsm1ka.widgetsyou;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.util.HashMap;

/** Draws every widget. Only android.graphics is used here, so the pictures can also be checked on a computer. */
final class Art {
    static final float R = 60;
    private static final Typeface BOLD = Typeface.create("sans-serif", Typeface.BOLD);
    private static final Typeface MEDIUM = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private static final HashMap<String, Path> PATHS = new HashMap<>();

    private final Canvas c;
    private final float w, h;
    private final Pal p;
    private final Data d;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final RectF rect = new RectF();

    private Art(Canvas c, float w, float h, Pal p, Data d) {
        this.c = c;
        this.w = w;
        this.h = h;
        this.p = p;
        this.d = d;
    }

    /** @param alpha opacity of the card, 0..255 */
    static void draw(int kind, Canvas canvas, int pxW, int pxH, Pal pal, Data data, int alpha) {
        float s = scale(kind, pxW, pxH);
        canvas.save();
        canvas.scale(s, s);
        new Art(canvas, pxW / s, pxH / s, pal, data).draw(kind, alpha);
        canvas.restore();
    }

    static float scale(int kind, int pxW, int pxH) {
        return Math.min(pxW / Kind.SIZE[kind][0], pxH / Kind.SIZE[kind][1]);
    }

    private void draw(int kind, int alpha) {
        switch (kind) {
            case Kind.DIGITAL: case Kind.CLOCK_DATE: card(p.card, alpha); break;
            case Kind.COOKIE: cookie(w / 2, h / 2, Math.min(w, h) / 2, 12, .05f, 0, fade(p.primaryC, alpha)); break;
            case Kind.WORLD: world(alpha); break;
            case Kind.DATE: date(alpha); break;
            case Kind.MONTH: month(alpha); break;
            case Kind.COUNTDOWN: countdown(alpha); break;
            case Kind.YEAR: year(alpha); break;
            case Kind.RING: ring(alpha); break;
            case Kind.WAVE: wave(alpha); break;
            case Kind.STORAGE: bar(alpha, Icons.FOLDER, L.t("Память"), d.storageText, d.storage, p.primaryC, p.onPrimaryC); break;
            case Kind.RAM: bar(alpha, Icons.MEMORY, L.t("Оперативка"), d.ramText, d.ram, p.third, p.onThird); break;
            case Kind.TOGGLES: toggles(alpha); break;
            case Kind.WEATHER: weather(alpha); break;
            case Kind.FORECAST: forecast(alpha); break;
            case Kind.PLAYER: player(alpha); break;
            case Kind.NOTE: note(alpha); break;
            case Kind.TODO: todo(alpha); break;
            case Kind.SEARCH: search(alpha); break;
            case Kind.PHOTO: photo(); break;
            case Kind.SUN: sun(alpha); break;
            case Kind.COUNTER: counter(alpha); break;
            default: break;
        }
    }

    // --- Time

    private void world(int alpha) {
        card(p.card, alpha);
        float pad = 20, gap = 12, rh = (h - 2 * pad - 2 * gap) / 3;
        for (int i = 0; i < 3; i++) round(pad, pad + i * (rh + gap), w - 2 * pad, rh, R - pad, i == 0 ? p.primary : p.card2);
    }

    private void date(int alpha) {
        float s = Math.min(w, h), x = w / 2, y = h / 2;
        cookie(x, y, s / 2, 8, .1f, .39f, fade(p.third, alpha));
        text(d.weekday, x, y - s * .27f, 40, p.onThird, BOLD, 0, s * .6f);
        text(String.valueOf(d.day), x, y + s * .02f, 172, p.onThird, BOLD, 0, s * .8f);
        text(d.monthOf, x, y + s * .29f, 38, p.onThird, BOLD, 0, s * .6f);
    }

    private void month(int alpha) {
        card(p.card, alpha);
        text(d.monthName, 40, 52, 38, p.primary, BOLD, -1, w - 80);
        int rows = (d.firstColumn + d.daysInMonth + 6) / 7;
        float left = 22, cw = (w - 2 * left) / 7, top = 84, rh = (h - top - 18) / (rows + 1);
        for (int i = 0; i < 7; i++) text(d.weekdays[i], left + cw * (i + .5f), top + rh / 2, 25, p.text2, MEDIUM, 0, cw);
        for (int i = 1; i <= d.daysInMonth; i++) {
            int n = d.firstColumn + i - 1;
            float x = left + cw * (n % 7 + .5f), y = top + rh * (n / 7 + 1.5f);
            boolean today = i == d.day;
            if (today) circle(x, y, Math.min(cw, rh) / 2 + 1, p.primary);
            text(String.valueOf(i), x, y, 27, today ? p.onPrimary : p.text, today ? BOLD : MEDIUM, 0, cw);
        }
    }

    private void countdown(int alpha) {
        card(p.primary, alpha);
        icon(Icons.PARTY, 38, 38, 82, p.onPrimary);
        String big = d.daysLeft == 0 ? L.t("Сегодня") : d.daysLeft < 0 ? L.t("Прошло") : d.daysLeft + " " + days(d.daysLeft);
        text(big, 38, h - 132, 112, p.onPrimary, BOLD, -1, w - 70);
        text(d.event, 40, h - 52, 34, fade(p.onPrimary, 220), MEDIUM, -1, w - 76);
    }

    static String days(int n) { return L.days(n); }

    private void year(int alpha) {
        card(p.card, alpha);
        int percent = Math.min(100, d.dayOfYear * 100 / d.daysInYear);
        float y = h / 2;
        text(String.valueOf(d.year), 46, y - 46, 42, p.text, BOLD, -1, w / 3);
        text(L.t("прошло ") + percent + "%", w - 46, y - 46, 42, p.primary, BOLD, 1, w / 2);
        int n = 24, on = Math.round(percent * n / 100f);
        if (percent < 100) on = Math.min(on, n - 1);
        float step = (w - 92 - 24) / (n - 1);
        for (int i = 0; i < n; i++) {
            float bh = i % 2 == 0 ? 76 : 56;
            round(46 + i * step, y + 38 - bh / 2, 24, bh, 12, i < on ? p.primary : i == on ? p.third : p.second);
        }
    }

    // --- Phone

    private void ring(int alpha) {
        float s = Math.min(w, h), x = w / 2, y = h / 2, r = s * .4f;
        circle(x, y, s / 2, fade(p.card, alpha));
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(s * .09f);
        paint.setColor(p.second);
        c.drawCircle(x, y, r, paint);
        paint.setColor(d.battery <= 15 && !d.charging ? LOW(p) : p.primary);
        paint.setStrokeCap(Paint.Cap.ROUND);
        rect.set(x - r, y - r, x + r, y + r);
        if (d.battery >= 100) c.drawCircle(x, y, r, paint);
        else c.drawArc(rect, -90, Math.max(1, 360 * d.battery / 100f), false, paint);
        paint.setStyle(Paint.Style.FILL);
        if (d.charging) icon(Icons.BOLT, x - 32, y - s * .25f, 64, p.primary);
        text(d.battery + "%", x, y + (d.charging ? s * .05f : 0), 108, p.text, BOLD, 0, s * .6f);
    }

    static int LOW(Pal p) { return p.dark ? 0xFFFFB4AB : 0xFFBA1A1A; }

    private void wave(int alpha) {
        boolean low = d.battery <= 15 && !d.charging;
        card(p.second, alpha);
        float y = h * (1 - Math.max(6, Math.min(96, d.battery)) / 100f);
        wavePath(y - 18, 26, fade(low ? LOW(p) : p.primary, 90));
        wavePath(y, -26, low ? LOW(p) : p.primary);
        // The label lies on the wave while it covers it, and on the empty part when the charge is low.
        boolean note = d.batteryNote.length() > 0;
        float ty = h - (note ? 116 : 84);
        boolean covered = y < ty - 72;
        int color = covered ? p.onPrimary : p.onSecond;
        if (!covered) ty = Math.max(96, Math.min(ty, y - (note ? 130 : 90)));
        text(d.battery + "%", 34, ty, 116, color, BOLD, -1, w - 68);
        if (note) text(d.batteryNote, 38, ty + 72, 33, color, MEDIUM, -1, w - 70);
    }

    private void wavePath(float y, float a, int color) {
        Path q = new Path();
        float s = w / 4;
        q.moveTo(0, y);
        for (int i = 0; i < 4; i++) q.quadTo(s * (i + .5f), y + (i % 2 == 0 ? -a : a), s * (i + 1), y);
        q.lineTo(w, h);
        q.lineTo(0, h);
        q.close();
        // Not a clip: on old Android a clip leaves jagged corners.
        q.op(rounded(0, 0, w, h, R), Path.Op.INTERSECT);
        paint.setColor(color);
        c.drawPath(q, paint);
    }

    private void bar(int alpha, String icon, String name, String value, int percent, int chip, int onChip) {
        card(p.card, alpha);
        // In a taller cell everything grows with it instead of leaving empty space around.
        float k = Math.max(1, Math.min(1.3f, h / 215)), y = h / 2, r = 42 * k, x = 30 + 2 * r + 18;
        circle(30 + r, y - 28 * k, r, chip);
        icon(icon, 30 + r - 24 * k, y - 52 * k, 48 * k, onChip);
        text(name, x, y - 48 * k, 36 * k, p.text, BOLD, -1, w - x - 22);
        text(value, x, y - 8 * k, 29 * k, p.text2, MEDIUM, -1, w - x - 22);
        float bh = 26 * k;
        round(32, y + 38 * k, w - 64, bh, bh / 2, p.second);
        round(32, y + 38 * k, Math.max(bh, (w - 64) * Math.min(100, percent) / 100f), bh, bh / 2, percent >= 90 ? LOW(p) : p.primary);
    }

    private void toggles(int alpha) {
        card(p.card, alpha);
        String[] icons = {Icons.FLASH, Icons.WIFI, Icons.BT, Icons.VOLUME};
        boolean[] on = {d.torch, d.wifi, d.bluetooth, false};
        float pad = 28, gap = 18, bw = (w - 2 * pad - 3 * gap) / 4, bh = h - 2 * pad;
        for (int i = 0; i < 4; i++) {
            float x = pad + i * (bw + gap);
            round(x, pad, bw, bh, on[i] ? 44 : bh / 2, on[i] ? p.primary : p.card2);
            icon(icons[i], x + bw / 2 - 34, h / 2 - 34, 68, on[i] ? p.onPrimary : p.text);
        }
    }

    // --- Weather

    private void weather(int alpha) {
        card(p.card, alpha);
        float r = Math.min(84, h / 2 - 16), x = 28 + r, y = h / 2;
        cookie(x, y, r, 10, .09f, 0, p.primary);
        icon(sky(d.code, d.night), x - 44, y - 44, 88, p.onPrimary);
        float left = x + r + 28;
        if (!d.hasWeather) {
            text(d.city.length() == 0 ? L.t("Выбери город") : d.city, left, y - 24, 44, p.text, BOLD, -1, w - left - 36);
            text(d.weatherNote, left, y + 32, 33, p.text2, MEDIUM, -1, w - left - 36);
            return;
        }
        float tw = text(degree(d.temp), left, y, 124, p.text, BOLD, -1, w * .34f);
        float room = w - left - tw - 70;
        text(sky(d.code), w - 40, y - 26, 42, p.text, BOLD, 1, room);
        String range = d.min.length > 0 ? degree(d.min[0]) + " / " + degree(d.max[0]) : "";
        text(d.city + " · " + range, w - 40, y + 28, 33, p.text2, MEDIUM, 1, room);
    }

    private void forecast(int alpha) {
        card(p.card, alpha);
        if (!d.hasWeather) {
            icon(Icons.SUN_CLOUD, w / 2 - 60, h / 2 - 120, 120, p.primary);
            text(d.city.length() == 0 ? L.t("Выбери город") : d.city, w / 2, h / 2 + 36, 46, p.text, BOLD, 0, w - 80);
            text(d.weatherNote, w / 2, h / 2 + 92, 34, p.text2, MEDIUM, 0, w - 80);
            return;
        }
        int n = Math.min(5, d.codes.length);
        float pad = 26, gap = 14, bw = (w - 2 * pad - gap * (n - 1)) / n, bh = h - 2 * pad;
        for (int i = 0; i < n; i++) {
            float x = pad + i * (bw + gap), m = x + bw / 2;
            int on = i == 0 ? p.onPrimary : p.text;
            round(x, pad, bw, bh, 56, i == 0 ? p.primary : p.card2);
            text(d.days[i], m, pad + bh * .14f, 36, on, BOLD, 0, bw - 16);
            icon(sky(d.codes[i], false), m - 37, pad + bh * .37f - 37, 74, on);
            text(degree(d.max[i]), m, pad + bh * .63f, 44, on, BOLD, 0, bw - 16);
            text(degree(d.min[i]), m, pad + bh * .84f, 35, i == 0 ? fade(on, 210) : p.text2, MEDIUM, 0, bw - 16);
        }
    }

    static String clock(int minutes) {
        int m = ((minutes % 1440) + 1440) % 1440;
        return m / 60 + ":" + (m % 60 < 10 ? "0" : "") + m % 60;
    }

    /** The sun on its path from sunrise to sunset; under the horizon at night. */
    private void sun(int alpha) {
        card(p.card, alpha);
        if (!d.hasWeather || d.sunrise < 0 || d.sunset <= d.sunrise) {
            icon(Icons.SUN, w / 2 - 60, h / 2 - 130, 120, p.primary);
            text(d.city.length() == 0 ? L.t("Выбери город") : d.city, w / 2, h / 2 + 30, 44, p.text, BOLD, 0, w - 70);
            text(d.weatherNote, w / 2, h / 2 + 86, 32, p.text2, MEDIUM, 0, w - 70);
            return;
        }
        float cx = w / 2, base = h * .58f, r = Math.min(w * .38f, base - 70);
        float t = (d.sunNow - d.sunrise) / (float) (d.sunset - d.sunrise);
        boolean day = t >= 0 && t <= 1;
        // the path and the part already gone
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(14);
        paint.setColor(p.second);
        rect.set(cx - r, base - r, cx + r, base + r);
        c.drawArc(rect, 180, 180, false, paint);
        if (day && t > 0) {
            paint.setColor(p.primary);
            c.drawArc(rect, 180, 180 * t, false, paint);
        }
        paint.setStyle(Paint.Style.FILL);
        round(28, base - 3, w - 56, 6, 3, p.card2);
        float a = (float) Math.PI * (1 - Math.max(0, Math.min(1, t)));
        float sx = cx + r * (float) Math.cos(a), sy = base - r * (float) Math.sin(a);
        if (day) {
            circle(sx, sy, 40, p.primary);
            icon(Icons.SUN, sx - 26, sy - 26, 52, p.onPrimary);
        } else {
            circle(cx, base - r * .45f, 40, p.second);
            icon(Icons.MOON, cx - 26, base - r * .45f - 26, 52, p.onSecond);
        }
        text(d.city, 36, 46, 32, p.text2, MEDIUM, -1, w * .34f);
        int len = d.sunset - d.sunrise;
        String length = len / 60 + L.t(" ч") + " " + len % 60 + L.t(" мин");
        text(clock(d.sunrise), 36, h - 98, 52, p.text, BOLD, -1, w / 2 - 40);
        text(L.t("Восход"), 38, h - 50, 30, p.text2, MEDIUM, -1, w / 2 - 40);
        text(clock(d.sunset), w - 36, h - 98, 52, p.text, BOLD, 1, w / 2 - 40);
        text(L.t("Закат"), w - 38, h - 50, 30, p.text2, MEDIUM, 1, w / 2 - 40);
        text(length, w / 2, base + 34, 28, p.text2, MEDIUM, 0, w / 2);
    }

    static String degree(int t) { return (t < 0 ? "−" + -t : String.valueOf(t)) + "°"; }

    /** WMO weather codes, as Open-Meteo sends them. */
    static String sky(int code, boolean night) {
        if (code == 0) return night ? Icons.MOON : Icons.SUN;
        if (code <= 2) return night ? Icons.MOON_CLOUD : Icons.SUN_CLOUD;
        if (code == 3) return Icons.CLOUD;
        if (code <= 48) return Icons.FOG;
        if (code >= 95) return Icons.STORM;
        if (code >= 71 && code <= 77 || code == 85 || code == 86) return Icons.SNOW;
        return Icons.RAIN;
    }

    static String sky(int code) {
        if (code == 0) return L.t("Ясно");
        if (code <= 2) return L.t("Облачно");
        if (code == 3) return L.t("Пасмурно");
        if (code <= 48) return L.t("Туман");
        if (code >= 95) return L.t("Гроза");
        if (code >= 71 && code <= 77 || code == 85 || code == 86) return L.t("Снег");
        if (code <= 57) return L.t("Морось");
        return code >= 80 ? L.t("Ливень") : L.t("Дождь");
    }

    // --- Every day

    /**
     * Where the player buttons are: left, top, right, bottom. The touch areas of the widget use the same numbers.
     * A tall widget has them in a full-width row under the cover, a low one next to it.
     */
    static float[] playerButtons(float w, float h) {
        if (h >= 520) return new float[]{40, h - 40 - 150, w - 40, h - 40};
        float r = Math.min(150, h / 2 - 40), left = 80 + 2 * r;
        return new float[]{left, h / 2 + 40, w - 40, h / 2 + 152};
    }

    private void player(int alpha) {
        card(p.card, alpha);
        boolean tall = h >= 520;
        float[] b = playerButtons(w, h);
        float r = tall ? Math.min(165, (b[1] - 40 - 74) / 2) : Math.min(150, h / 2 - 40);
        float x = 40 + r, y = tall ? 40 + r : h / 2;
        Path shape = cookiePath(x, y, r, 9, .06f, 0);
        if (d.cover != null) {
            picture(d.cover, shape, x - r, y - r, 2 * r, 2 * r);
        } else {
            paint.setColor(p.primaryC);
            c.drawPath(shape, paint);
            icon(Icons.MUSIC, x - 62, y - 62, 124, p.onPrimaryC);
        }
        float left = x + r + 40, room = w - left - 40;
        text(d.title, left, tall ? y - 32 : y - 112, tall ? 58 : 48, p.text, BOLD, -1, room);
        text(d.artist, left, tall ? y + 40 : y - 54, tall ? 42 : 34, p.text2, MEDIUM, -1, room);
        float line = tall ? 18 : 14, ly = tall ? b[1] - 50 : y - 8, lw = b[2] - b[0];
        round(b[0], ly, lw, line, line / 2, p.second);
        if (d.progress > 0) round(b[0], ly, Math.max(line, lw * Math.min(1, d.progress)), line, line / 2, p.primary);
        // 3 : 5 : 3, the same weights as the touch areas in w_player.xml
        float gap = tall ? 16 : 12, u = (lw - 2 * gap) / 11, bh = b[3] - b[1], z = tall ? 80 : 62;
        String[] icons = {Icons.PREV, d.playing ? Icons.PAUSE : Icons.PLAY, Icons.NEXT};
        float bx = b[0];
        for (int i = 0; i < 3; i++) {
            float bw = u * (i == 1 ? 5 : 3);
            round(bx, b[1], bw, bh, i == 1 && d.playing ? bh / 3 : bh / 2, i == 1 ? p.primary : p.second);
            icon(icons[i], bx + bw / 2 - z / 2, b[1] + bh / 2 - z / 2, z, i == 1 ? p.onPrimary : p.onSecond);
            bx += bw + gap;
        }
    }

    private void counter(int alpha) {
        card(p.card, alpha);
        boolean reached = d.goal > 0 && d.count >= d.goal;
        text(d.counterTitle, 36, 50, 34, p.text, BOLD, -1, w - 130);
        icon(Icons.EDIT, w - 84, 22, 52, p.text2);
        float x = w / 2, y = h * .5f, rr = Math.min(w, h) * .25f;
        cookie(x, y, rr, 9, .08f, 0, reached ? p.primary : p.primaryC);
        text(String.valueOf(d.count), x, y, d.count > 999 ? 74 : d.count > 99 ? 92 : 112, reached ? p.onPrimary : p.onPrimaryC, BOLD, 0, rr * 1.7f);
        if (d.goal > 0) {
            float bw = w - 72, bh = 18, by = h - 70;
            round(36, by, bw, bh, bh / 2, p.second);
            round(36, by, Math.max(bh, bw * Math.min(1, d.count / (float) d.goal)), bh, bh / 2, p.primary);
            text(reached ? L.t("Цель выполнена") : d.count + L.t(" из ") + d.goal, x, by - 30, 30, reached ? p.primary : p.text2, reached ? BOLD : MEDIUM, 0, w - 72);
        }
    }

    private void note(int alpha) {
        card(p.third, alpha);
        boolean empty = d.note.trim().length() == 0;
        String s = empty ? L.t("Нажми, чтобы записать") : d.note.trim();
        float size = s.length() > 90 ? 32 : s.length() > 45 ? 37 : 44, line = size * 1.28f;
        int max = (int) ((h - 130) / line);
        lines(s, 36, 36 + line / 2, size, line, max, empty ? fade(p.onThird, 190) : p.onThird, w - 72);
        text(d.noteDate, 36, h - 58, 30, fade(p.onThird, 200), MEDIUM, -1, w - 140);
        icon(Icons.EDIT, w - 90, h - 86, 54, p.onThird);
    }

    private void lines(String s, float x, float y, float size, float line, int max, int color, float room) {
        font(size, BOLD);
        int n = 0;
        for (String part : s.split("\n")) {
            StringBuilder b = new StringBuilder();
            for (String word : part.split(" ")) {
                String next = b.length() == 0 ? word : b + " " + word;
                if (b.length() > 0 && paint.measureText(next) > room) {
                    if (n == max - 1) {
                        text(next, x, y + n * line, size, color, BOLD, -1, room, true);
                        return;
                    }
                    text(b.toString(), x, y + n++ * line, size, color, BOLD, -1, room, true);
                    font(size, BOLD);
                    next = word;
                }
                b.setLength(0);
                b.append(next);
            }
            if (n >= max) return;
            text(b.toString(), x, y + n++ * line, size, color, BOLD, -1, room, true);
            font(size, BOLD);
        }
    }

    /** Header and four rows, each a fifth of the height: the same as the touch areas in w_todo.xml. */
    private void todo(int alpha) {
        card(p.card, alpha);
        float rh = (h - 28) / 5, x = 34;
        int done = 0;
        for (boolean b : d.done) if (b) done++;
        text(L.t("Дела"), x, 14 + rh / 2, 41, p.text, BOLD, -1, w / 2);
        if (d.todo.length > 0) text(done + L.t(" из ") + d.todo.length, w - x, 14 + rh / 2, 32, p.primary, BOLD, 1, w / 3);
        if (d.todo.length == 0) text(L.t("Нажми, чтобы добавить"), x, 14 + rh * 1.5f, 32, p.text2, MEDIUM, -1, w - 2 * x);
        for (int i = 0; i < Math.min(4, d.todo.length); i++) {
            float y = 14 + rh * (i + 1.5f);
            icon(d.done[i] ? Icons.CHECK : Icons.CIRCLE, x - 4, y - 25, 50, d.done[i] ? fade(p.primary, 170) : p.primary);
            paint.setStrikeThruText(d.done[i]);
            text(d.todo[i], x + 62, y, 34, d.done[i] ? p.text2 : p.text, MEDIUM, -1, w - 2 * x - 62, true);
            paint.setStrikeThruText(false);
        }
    }

    private void search(int alpha) {
        float b = h, gap = 14;
        round(0, 0, w - b - gap, h, h / 2, fade(p.card, alpha));
        icon(Icons.SEARCH, 42, h / 2 - 33, 66, p.primary);
        text(L.t("Поиск"), 132, h / 2, 42, p.text2, MEDIUM, -1, w - b - 180);
        round(w - b, 0, b, h, h * .32f, p.primary);
        icon(Icons.MIC, w - b / 2 - 35, h / 2 - 35, 70, p.onPrimary);
    }

    private void photo() {
        float s = Math.min(w, h), x = w / 2, y = h / 2;
        Path q;
        if (d.shape == 1) {
            q = new Path();
            rect.set(x - s / 2, y - s / 2, x + s / 2, y + s / 2);
            float a = s / 2, b = s * .13f;
            q.addRoundRect(rect, new float[]{a, a, a, a, b, b, a, a}, Path.Direction.CW);
        } else if (d.shape == 2) {
            q = new Path();
            q.addCircle(x, y, s / 2, Path.Direction.CW);
        } else if (d.shape == 3) {
            q = new Path();
            rect.set(0, 0, w, h);
            q.addRoundRect(rect, new float[]{R, R, R, R, R, R, R, R}, Path.Direction.CW);
        } else {
            q = cookiePath(x, y, s / 2, 7, .09f, 0);
        }
        if (d.photo != null) {
            boolean full = d.shape == 3;
            picture(d.photo, q, full ? 0 : x - s / 2, full ? 0 : y - s / 2, full ? w : s, full ? h : s);
            return;
        }
        paint.setColor(p.primaryC);
        c.drawPath(q, paint);
        icon(Icons.IMAGE, x - 60, y - 88, 120, p.onPrimaryC);
        text(L.t("Выбери фото"), x, y + 70, 36, p.onPrimaryC, BOLD, 0, s * .7f);
    }

    // --- Tools

    static int fade(int color, int alpha) { return color & 0xFFFFFF | ((color >>> 24) * alpha / 255) << 24; }

    private void card(int color, int alpha) { round(0, 0, w, h, R, fade(color, alpha)); }

    private void round(float x, float y, float rw, float rh, float r, int color) {
        paint.setColor(color);
        r = Math.min(r, Math.min(rw, rh) / 2);
        rect.set(x, y, x + rw, y + rh);
        c.drawRoundRect(rect, r, r, paint);
    }

    private Path rounded(float x, float y, float rw, float rh, float r) {
        Path q = new Path();
        rect.set(x, y, x + rw, y + rh);
        q.addRoundRect(rect, new float[]{r, r, r, r, r, r, r, r}, Path.Direction.CW);
        return q;
    }

    private void circle(float x, float y, float r, int color) {
        paint.setColor(color);
        c.drawCircle(x, y, r, paint);
    }

    private void cookie(float x, float y, float r, int n, float k, float turn, int color) {
        paint.setColor(color);
        c.drawPath(cookiePath(x, y, r, n, k, turn), paint);
    }

    static Path cookiePath(float x, float y, float r, int n, float k, float turn) {
        Path q = new Path();
        for (int i = 0; i < 240; i++) {
            double a = i / 240.0 * 2 * Math.PI, l = r * (1 + k * Math.cos(n * a)) / (1 + k);
            float px = (float) (x + l * Math.cos(a + turn)), py = (float) (y + l * Math.sin(a + turn));
            if (i == 0) q.moveTo(px, py);
            else q.lineTo(px, py);
        }
        q.close();
        return q;
    }

    private void picture(Bitmap b, Path shape, float x, float y, float pw, float ph) {
        float k = Math.max(pw / b.getWidth(), ph / b.getHeight());
        Matrix m = new Matrix();
        m.setScale(k, k);
        m.postTranslate(x + (pw - b.getWidth() * k) / 2, y + (ph - b.getHeight() * k) / 2);
        BitmapShader shader = new BitmapShader(b, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        shader.setLocalMatrix(m);
        paint.setColor(0xFF000000);
        paint.setShader(shader);
        c.drawPath(shape, paint);
        paint.setShader(null);
    }

    private void font(float size, Typeface face) {
        paint.setTypeface(face);
        paint.setTextSize(size);
    }

    private float text(String s, float x, float y, float size, int color, Typeface face, int align, float room) {
        return text(s, x, y, size, color, face, align, room, false);
    }

    /**
     * Text with its middle at y. Too long: first smaller (down to 60%), then cut with an ellipsis.
     * @param align -1 left, 0 center, 1 right
     */
    private float text(String s, float x, float y, float size, int color, Typeface face, int align, float room, boolean keepSize) {
        if (s == null || s.length() == 0) return 0;
        font(size, face);
        float tw = paint.measureText(s);
        if (tw > room && !keepSize) {
            paint.setTextSize(Math.max(size * .6f, size * room / tw));
            tw = paint.measureText(s);
        }
        if (tw > room + 1) {
            int n = s.length();
            while (n > 1 && paint.measureText(s.substring(0, n) + "…") > room) n--;
            s = s.substring(0, n).trim() + "…";
            tw = paint.measureText(s);
        }
        paint.setColor(color);
        c.drawText(s, align < 0 ? x : align == 0 ? x - tw / 2 : x - tw, y + paint.getTextSize() * .355f, paint);
        return tw;
    }

    private void icon(String data, float x, float y, float size, int color) { icon(c, paint, data, x, y, size, color); }

    static void icon(Canvas c, Paint paint, String data, float x, float y, float size, int color) {
        Path q;
        synchronized (PATHS) {
            q = PATHS.get(data);
            if (q == null) PATHS.put(data, q = parse(data));
        }
        c.save();
        c.translate(x, y);
        c.scale(size / 960, size / 960);
        c.translate(0, 960);
        paint.setColor(color);
        c.drawPath(q, paint);
        c.restore();
    }

    /** SVG path data without arcs, which is all the icon set needs. */
    static Path parse(String s) {
        Path q = new Path();
        int i = 0, n = s.length();
        char cmd = 0;
        float x = 0, y = 0, sx = 0, sy = 0, cx = 0, cy = 0;
        char last = 0;
        float[] a = new float[6];
        while (true) {
            while (i < n && (s.charAt(i) == ' ' || s.charAt(i) == ',')) i++;
            if (i >= n) return q;
            if (Character.isLetter(s.charAt(i))) cmd = s.charAt(i++);
            char u = Character.toUpperCase(cmd);
            boolean rel = u != cmd;
            if (u == 'Z') {
                q.close();
                x = sx;
                y = sy;
                last = u;
                continue;
            }
            int need = u == 'H' || u == 'V' ? 1 : u == 'C' ? 6 : u == 'S' || u == 'Q' ? 4 : 2;
            for (int k = 0; k < need; k++) {
                while (s.charAt(i) == ' ' || s.charAt(i) == ',') i++;
                int from = i;
                if (s.charAt(i) == '-') i++;
                boolean dot = false;
                while (i < n && (Character.isDigit(s.charAt(i)) || s.charAt(i) == '.' && !dot)) dot |= s.charAt(i++) == '.';
                a[k] = Float.parseFloat(s.substring(from, i));
                if (rel) a[k] += u == 'V' || u != 'H' && k % 2 == 1 ? y : x;
            }
            float ox = x, oy = y;
            x = u == 'V' ? x : a[u == 'H' ? 0 : need - 2];
            y = u == 'H' ? y : a[need - 1];
            switch (u) {
                case 'M': q.moveTo(x, y); sx = x; sy = y; cmd = rel ? 'l' : 'L'; break;
                case 'Q': cx = a[0]; cy = a[1]; q.quadTo(cx, cy, x, y); break;
                case 'T':
                    cx = last == 'Q' || last == 'T' ? 2 * ox - cx : ox;
                    cy = last == 'Q' || last == 'T' ? 2 * oy - cy : oy;
                    q.quadTo(cx, cy, x, y);
                    break;
                case 'C': cx = a[2]; cy = a[3]; q.cubicTo(a[0], a[1], cx, cy, x, y); break;
                case 'S': {
                    boolean smooth = last == 'C' || last == 'S';
                    float bx = smooth ? 2 * ox - cx : ox, by = smooth ? 2 * oy - cy : oy;
                    cx = a[0];
                    cy = a[1];
                    q.cubicTo(bx, by, cx, cy, x, y);
                    break;
                }
                default: q.lineTo(x, y);
            }
            last = u;
        }
    }
}
