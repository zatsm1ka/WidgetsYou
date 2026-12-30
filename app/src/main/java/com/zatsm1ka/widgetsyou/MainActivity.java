package com.zatsm1ka.widgetsyou;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/** Two pages: the list of widgets and the colors. */
public class MainActivity extends Activity {
    private static final String[] NAMES = {null, "Цифровые часы", "Часы-печенька", "Часы с датой", "Мировое время", "Дата в фигуре", "Календарь на месяц",
            "Обратный отсчёт", "Прогресс года", "Батарея-кольцо", "Батарея-волна", "Память", "Оперативка", "Быстрые кнопки", "Погода сейчас",
            "Прогноз на 5 дней", "Плеер", "Заметка", "Список дел", "Поиск", "Фото в фигуре", "Восход и закат", "Счётчик"};

    private final Handler handler = new Handler();
    private Ui ui;
    private int page, role, hash;
    private ImageView preview;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) {
            page = state.getInt("page");
            role = state.getInt("role");
        }
        show();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt("page", page);
        out.putInt("role", role);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The wallpaper or the system colors may have changed while the app was closed.
        if (hash != Look.hash(this)) show();
        Widgets.tick(this);
    }

    private void show() {
        show(0);
    }

    private void show(final int scroll) {
        hash = Look.hash(this);
        ui = new Ui(this);
        ViewGroup[] outer = new ViewGroup[1];
        LinearLayout body = ui.screen(true, outer);
        final View list = outer[0].getChildAt(0);
        outer[0].addView(tabs());
        if (page == 0) gallery(body);
        else colors(body);
        setContentView(outer[0]);
        if (scroll > 0) {
            list.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    list.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    list.scrollTo(0, scroll);
                }
            });
        }
        this.list = list;
    }

    private View list;

    /** The page again, at the same place. */
    private void again() { show(list == null ? 0 : list.getScrollY()); }

    private View tabs() {
        LinearLayout r = ui.row();
        r.setPadding(ui.px(16), ui.px(8), ui.px(16), ui.px(10));
        String[] names = {L.t("Виджеты"), L.t("Цвета")}, icons = {Icons.WIDGETS, Icons.PALETTE};
        for (int i = 0; i < 2; i++) {
            final int n = i;
            boolean on = page == i;
            LinearLayout t = ui.column();
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, ui.px(8), 0, ui.px(8));
            t.setBackground(ui.shape(on ? ui.p.primaryC : ui.p.card, on ? 30 : 18));
            int color = on ? ui.p.onPrimaryC : ui.p.text2;
            t.addView(new Ui.IconView(this, icons[i], color), new LinearLayout.LayoutParams(ui.px(26), ui.px(26)));
            TextView label = ui.text(names[i], 13, color, true);
            label.setGravity(Gravity.CENTER);
            t.addView(label);
            t.setSelected(on);
            t.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (page == n) return;
                    page = n;
                    show();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            if (i > 0) lp.leftMargin = ui.px(8);
            r.addView(t, lp);
        }
        return r;
    }

    // --- Widgets

    private void gallery(LinearLayout body) {
        body.addView(ui.title("WidgetsYou"));
        TextView t = ui.text(pinning() ? L.t("Нажми на виджет, чтобы добавить его на экран.") : L.t("Удержи палец на домашнем экране, открой «Виджеты» и найди WidgetsYou."), 15, ui.onPage(), false);
        t.setAlpha(.8f);
        t.setPadding(ui.px(4), 0, ui.px(4), ui.px(6));
        body.addView(t);
        String[] heads = {L.t("Время"), L.t("Телефон"), L.t("Погода"), L.t("На каждый день")};
        int[][] groups = {{1, 2, 3, 4, 5, 6, 7, 8}, {9, 10, 11, 12, 13}, {14, 15, Kind.SUN}, {16, 19, 17, 18, 20, Kind.COUNTER}};
        int width = getResources().getDisplayMetrics().widthPixels - ui.px(32), half = (width - ui.px(12)) / 2;
        for (int s = 0; s < 4; s++) {
            TextView head = ui.text(heads[s], 20, ui.onPage(), true);
            head.setPadding(ui.px(4), ui.px(22), 0, 0);
            body.addView(head);
            LinearLayout r = null;
            for (int kind : groups[s]) {
                boolean wide = Kind.isWide(kind);
                if (wide) {
                    r = null;
                    body.addView(item(kind, width), Ui.gap(ui.px(14)));
                    continue;
                }
                if (r == null) {
                    r = new LinearLayout(this);
                    body.addView(r, Ui.gap(ui.px(14)));
                    r.addView(item(kind, half), new LinearLayout.LayoutParams(half, -2));
                } else {
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(half, -2);
                    lp.leftMargin = ui.px(12);
                    r.addView(item(kind, half), lp);
                    r = null;
                }
            }
        }
        LinearLayout lang = ui.card(body);
        ui.section(lang, L.t("Язык"));
        // each language is named in itself, so it can be found whatever the current one is
        final int now = L.choice(this);
        ui.chips(lang, new String[]{L.t("Авто"), "English"}, now == L.AUTO ? 0 : now == L.EN ? 1 : -1, new Ui.Pick() {
            @Override
            public void pick(int n) { language(n == 0 ? L.AUTO : L.EN); }
        });
        View space = new View(this);
        lang.addView(space, new LinearLayout.LayoutParams(1, ui.px(8)));
        ui.chips(lang, new String[]{"Русский", "Українська"}, now == L.RU ? 0 : now == L.UK ? 1 : -1, new Ui.Pick() {
            @Override
            public void pick(int n) { language(n == 0 ? L.RU : L.UK); }
        });

        LinearLayout c = ui.card(body);
        ui.section(c, L.t("О приложении"));
        ui.hint(c, L.t("Версия ") + version() + L.t(", сделал zatsm1ka. Код открыт: github.com/zatsm1ka/WidgetsYou\n\nПогода: Open-Meteo.com. Значки: Material Symbols от Google."));
    }

    private String version() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "";
        }
    }

    /** The real widget, not a picture of it: what is seen here is what lands on the screen. */
    private View item(final int kind, int width) {
        LinearLayout l = ui.column();
        int height = Math.round(width * Kind.SIZE[kind][1] / Kind.SIZE[kind][0]);
        FrameLayout box = new FrameLayout(this);
        try {
            box.addView(Widgets.build(this, kind, 0, width, height).apply(getApplicationContext(), box), new FrameLayout.LayoutParams(width, height));
        } catch (RuntimeException e) {
            ImageView v = new ImageView(this);
            v.setImageBitmap(Widgets.picture(this, kind, width, height, ui.p, Load.data(this, kind, 0), 255));
            box.addView(v);
        }
        View cover = new View(this);
        cover.setContentDescription(L.t("Добавить: ") + L.t(NAMES[kind]));
        cover.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { pin(kind); }
        });
        box.addView(cover, new FrameLayout.LayoutParams(width, height));
        l.addView(box, new LinearLayout.LayoutParams(width, height));
        TextView t = ui.text(L.t(NAMES[kind]), 14, ui.onPage(), true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, ui.px(6), 0, 0);
        l.addView(t);
        return l;
    }

    private boolean pinning() {
        if (Build.VERSION.SDK_INT < 26) return false;
        try {
            return (Boolean) AppWidgetManager.class.getMethod("isRequestPinAppWidgetSupported").invoke(AppWidgetManager.getInstance(this));
        } catch (Exception e) {
            return false;
        }
    }

    private void pin(int kind) {
        boolean asked = false;
        try {
            if (pinning()) {
                asked = (Boolean) AppWidgetManager.class.getMethod("requestPinAppWidget", ComponentName.class, Bundle.class, android.app.PendingIntent.class)
                        .invoke(AppWidgetManager.getInstance(this), new ComponentName(this, Providers.CLASSES[kind]), null, null);
            }
        } catch (Exception ignored) {
        }
        if (!asked) Toast.makeText(this, L.t("Удержи палец на домашнем экране → Виджеты → WidgetsYou"), Toast.LENGTH_LONG).show();
    }

    // --- Colors

    private void colors(LinearLayout body) {
        body.addView(ui.title(L.t("Цвета")));
        final SharedPreferences prefs = Look.prefs(this);

        preview = new ImageView(this);
        body.addView(preview, new LinearLayout.LayoutParams(-1, -2));
        drawPreview();

        LinearLayout c = ui.card(body);
        ui.section(c, L.t("Откуда брать цвет"));
        final int source = Look.source(this);
        ui.chips(c, new String[]{L.t("Как в системе"), L.t("По обоям"), L.t("Свой")}, source, new Ui.Pick() {
            @Override
            public void pick(int n) {
                if (n == Look.SYSTEM && !Look.hasSystem()) toast(L.t("Цвета системы есть на Android 12 и новее. Попробуй «По обоям»."));
                else if (n == Look.WALLPAPER && !Look.hasWallpaper()) toast(L.t("Цвета обоев доступны с Android 8.1. Выбери свой цвет."));
                else set("source", n);
            }
        });
        ui.hint(c, source == Look.SYSTEM ? L.t("Та же палитра, что у шторки и настроек телефона. На прошивках, близких к AOSP, она меняется вместе с обоями.")
                : source == Look.WALLPAPER ? L.t("Приложение само берёт главный цвет обоев. Подходит, если прошивка не меняет цвета системы.")
                : L.t("Цвет выбираешь ты, ниже."));

        c = ui.card(body);
        ui.section(c, L.t("Тема"));
        ui.chips(c, new String[]{L.t("Как в системе"), L.t("Светлая"), L.t("Тёмная")}, Look.mode(this), new Ui.Pick() {
            @Override
            public void pick(int n) { set("mode", n); }
        });

        c = ui.card(body);
        ui.section(c, L.t("Настроить подробно"));
        ui.chips(c, new String[]{L.t("Главный"), L.t("Карточки"), L.t("Акцент")}, role, new Ui.Pick() {
            @Override
            public void pick(int n) {
                role = n;
                again();
            }
        });
        String[] about = {L.t("Часы, кнопки, полоски и выделения."), L.t("Фон виджетов. Текст на нём сам станет светлым или тёмным."), L.t("Дата в фигуре, заметка и мелкие детали.")};
        ui.hint(c, about[role]);
        editor(c, prefs);

        c = ui.card(body);
        ui.section(c, L.t("Прозрачность карточек"));
        final TextView value = ui.text(percent(Look.alpha(this)), 15, ui.p.primary, true);
        c.addView(value);
        SeekBar bar = new SeekBar(this);
        bar.setMax(100);
        bar.setProgress(100 - Look.alpha(this) * 100 / 255);
        bar.getProgressDrawable().setTint(ui.p.primary);
        bar.getThumb().setTint(ui.p.primary);
        bar.setPadding(ui.px(12), ui.px(14), ui.px(12), ui.px(14));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar b, int n, boolean user) {
                if (!user) return;
                prefs.edit().putInt("alpha", 255 - n * 255 / 100).apply();
                value.setText(percent(Look.alpha(MainActivity.this)));
                drawPreview();
            }

            @Override
            public void onStartTrackingTouch(SeekBar b) {}

            @Override
            public void onStopTrackingTouch(SeekBar b) {
                hash = Look.hash(MainActivity.this);
                Widgets.updateAll(MainActivity.this);
            }
        });
        c.addView(bar);

        c = ui.card(body);
        ui.section(c, L.t("Без фона"));
        ui.hint(c, L.t("Текст ляжет прямо на обои, с лёгкой тенью. Выбери виджеты:"));
        LinearLayout grid = ui.column();
        c.addView(grid);
        bare(grid);

        TextView reset = ui.button(L.t("Сбросить все цвета"), false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().remove("source").remove("mode").remove("accent").remove("cards").remove("extra").remove("alpha").apply();
                role = 0;
                changed();
            }
        });
        body.addView(reset, Ui.gap(ui.px(16)));
    }

    /** Two chips in a row, each switches the card of one kind of widget on or off. */
    private void bare(final LinearLayout grid) {
        grid.removeAllViews();
        LinearLayout r = null;
        for (int i = 0; i < Look.BARE.length; i++) {
            final int kind = Look.BARE[i];
            final boolean on = Look.bare(this, kind);
            if (i % 2 == 0) {
                r = ui.row();
                grid.addView(r, Ui.gap(ui.px(i == 0 ? 4 : 8)));
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1);
            if (i % 2 == 1) lp.leftMargin = ui.px(8);
            r.addView(ui.chip(L.t(Look.BARE_NAMES[i]), on, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Look.prefs(MainActivity.this).edit().putBoolean("bare_" + kind, !on).apply();
                    bare(grid);
                    Widgets.update(MainActivity.this, kind);
                }
            }), lp);
        }
    }

    private static String percent(int alpha) { return 100 - alpha * 100 / 255 + "%"; }

    private int current() {
        if (role == 1) return ui.p.card;
        if (role == 2) return Look.extra(this) != 0 ? Look.extra(this) : ui.p.third;
        return Look.source(this) == Look.CUSTOM ? Look.accent(this) : ui.p.primary;
    }

    private void editor(LinearLayout c, final SharedPreferences prefs) {
        boolean auto = role == 0 ? Look.source(this) != Look.CUSTOM : prefs.getInt(role == 1 ? "cards" : "extra", 0) == 0;
        if (role > 0) {
            LinearLayout r = ui.column();
            ui.chips(r, new String[]{L.t("Автоматически"), L.t("Свой цвет")}, auto ? 0 : 1, new Ui.Pick() {
                @Override
                public void pick(int n) { set(role == 1 ? "cards" : "extra", n == 0 ? 0 : current() | 0xFF000000); }
            });
            c.addView(r, Ui.gap(ui.px(12)));
            if (auto) return;
        }
        // Ready colors
        for (int line = 0; line < 2; line++) {
            LinearLayout r = new LinearLayout(this);
            for (int i = 0; i < 6; i++) {
                final int color = Look.PRESETS[line * 6 + i];
                FrameLayout cell = new FrameLayout(this);
                View dot = new View(this);
                dot.setBackground(ui.shape(color, current() == color ? 14 : 24));
                cell.addView(dot, new FrameLayout.LayoutParams(ui.px(42), ui.px(42), Gravity.CENTER));
                if (current() == color) cell.addView(new Ui.IconView(this, Icons.DONE, 0xFFFFFFFF), new FrameLayout.LayoutParams(ui.px(24), ui.px(24), Gravity.CENTER));
                cell.setContentDescription(L.t("Цвет ") + hex(color));
                cell.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        store(color);
                        changed();
                    }
                });
                r.addView(cell, new LinearLayout.LayoutParams(0, ui.px(52), 1));
            }
            c.addView(r, Ui.gap(ui.px(line == 0 ? 12 : 0)));
        }

        final EditText hex = ui.field("#6B4EA2", hex(current()), 1);
        final boolean[] self = {false};
        final PickerView picker = new PickerView(this, current(), new PickerView.Listener() {
            @Override
            public void color(int color, boolean done) {
                store(color);
                self[0] = true;
                hex.setText(hex(color));
                self[0] = false;
                drawPreview();
                // Not right away: the touch is still being delivered to the view that the new page replaces.
                handler.removeCallbacks(rebuild);
                if (done) handler.post(rebuild);
            }
        });
        c.addView(picker, Ui.gap(ui.px(12)));
        hex.setImeOptions(EditorInfo.IME_ACTION_DONE);
        hex.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int n) {}

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int n) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (self[0]) return;
                String t = s.toString().trim().replace("#", "");
                if (!t.matches("[0-9a-fA-F]{6}")) return;
                int color = 0xFF000000 | Integer.parseInt(t, 16);
                store(color);
                picker.set(color);
                drawPreview();
                handler.removeCallbacks(late);
                handler.postDelayed(late, 400);
            }
        });
        TextView label = ui.text(L.t("Код цвета (HEX)"), 14, ui.p.text2, false);
        c.addView(label, Ui.gap(ui.px(14)));
        c.addView(hex, Ui.gap(ui.px(6)));
    }

    /** Widgets follow the typed color without rebuilding the page under the keyboard. */
    private final Runnable late = new Runnable() {
        @Override
        public void run() { Widgets.updateAll(MainActivity.this); }
    };

    private final Runnable rebuild = new Runnable() {
        @Override
        public void run() {
            if (!isFinishing()) changed();
        }
    };

    private static String hex(int color) { return String.format(Locale.US, "#%06X", color & 0xFFFFFF); }

    private void store(int color) {
        SharedPreferences.Editor e = Look.prefs(this).edit();
        if (role == 0) e.putInt("accent", color).putInt("source", Look.CUSTOM);
        else e.putInt(role == 1 ? "cards" : "extra", color);
        e.apply();
    }

    private void language(int lang) {
        L.choose(this, lang);
        changed();
    }

    private void set(String key, int value) {
        Look.prefs(this).edit().putInt(key, value).apply();
        changed();
    }

    private void changed() {
        again();
        Widgets.updateAll(this);
    }

    private void drawPreview() {
        int w = getResources().getDisplayMetrics().widthPixels - ui.px(32), g = ui.px(10), s = (w - 2 * g) / 3;
        Bitmap b = Bitmap.createBitmap(w, s, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Pal p = Look.pal(this);
        int[] kinds = {Kind.DATE, Kind.RING, Kind.TODO};
        for (int i = 0; i < 3; i++) {
            Data d = Load.data(this, kinds[i], 0);
            if (kinds[i] == Kind.TODO) {
                d.todo = new String[]{L.t("Обои"), L.t("Виджеты"), L.t("Иконки"), L.t("Готово")};
                d.done = new boolean[]{true, true, false, false};
            }
            c.save();
            c.translate(i * (s + g), 0);
            Art.draw(kinds[i], c, s, s, p, d, Look.alpha(this));
            c.restore();
        }
        preview.setImageBitmap(b);
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
