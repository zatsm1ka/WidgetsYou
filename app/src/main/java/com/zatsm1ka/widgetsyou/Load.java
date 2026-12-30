package com.zatsm1ka.widgetsyou;

import android.app.ActivityManager;
import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.net.wifi.WifiManager;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Environment;
import android.os.PowerManager;
import android.os.StatFs;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;

/** Collects what a widget shows. Only what this kind needs is read. */
final class Load {

    private Load() {}

    static Data data(Context c, int kind, int id) {
        Data d = new Data();
        SharedPreferences p = Look.prefs(c);
        switch (kind) {
            case Kind.CLOCK_DATE: case Kind.DATE: case Kind.MONTH: case Kind.YEAR: calendar(d); break;
            case Kind.COUNTDOWN: countdown(d, p, id); break;
            case Kind.RING: case Kind.WAVE: battery(c, d); break;
            case Kind.STORAGE: storage(d); break;
            case Kind.RAM: ram(c, d); break;
            case Kind.TOGGLES: toggles(c, d); break;
            case Kind.WEATHER: case Kind.FORECAST: case Kind.SUN: weather(p, d); break;
            case Kind.COUNTER: counter(p, d, id); break;
            case Kind.PLAYER: MediaService.fill(c, d); break;
            case Kind.NOTE:
                d.note = p.getString("note_" + id, "");
                d.noteDate = p.getString("noteDate_" + id, "");
                break;
            case Kind.TODO: todo(p, d, id); break;
            case Kind.PHOTO:
                d.shape = p.getInt("shape_" + id, 0);
                d.photo = id == 0 ? null : BitmapFactory.decodeFile(photo(c, id).getPath());
                break;
            default: break;
        }
        if (id == 0) sample(d, kind);
        return d;
    }

    /** The list in the app shows filled widgets, not empty ones asking for a city or a note. */
    private static void sample(Data d, int kind) {
        if (kind == Kind.NOTE) {
            d.note = L.t("Купить мандарины и гирлянду");
            d.noteDate = L.t("Сегодня");
        } else if (kind == Kind.TODO) {
            d.todo = new String[]{L.t("Поменять обои"), L.t("Поставить виджеты"), L.t("Выбрать цвет"), L.t("Похвастаться")};
            d.done = new boolean[]{true, false, false, false};
        } else if (kind == Kind.PLAYER && d.progress < 0 && !d.playing) {
            d.title = L.t("Название песни");
            d.artist = L.t("Исполнитель");
            d.progress = .4f;
        } else if (kind == Kind.COUNTER) {
            d.count = 5;
            d.goal = 8;
        } else if (kind == Kind.SUN && d.sunrise < 0) {
            d.city = L.t("Твой город");
            d.hasWeather = true;
            d.sunrise = 8 * 60 + 1;
            d.sunset = 16 * 60;
            d.sunNow = 12 * 60 + 30;
        } else if ((kind == Kind.WEATHER || kind == Kind.FORECAST) && !d.hasWeather) {
            d.hasWeather = true;
            d.city = L.t("Твой город");
            d.temp = 21;
            d.code = 1;
            d.codes = new int[]{1, 0, 3, 61, 0};
            d.max = new int[]{23, 25, 20, 18, 24};
            d.min = new int[]{14, 15, 13, 11, 14};
            String[] s = L.shortDays();
            d.days = new String[]{s[1], s[2], s[3], s[4], s[5]};
        }
    }

    static File photo(Context c, int id) { return new File(c.getFilesDir(), "photo_" + id + ".jpg"); }

    private static String format(String pattern, Date date) { return new SimpleDateFormat(pattern, L.locale()).format(date); }

    static String capital(String s) { return s.length() == 0 ? s : s.substring(0, 1).toUpperCase(L.locale()) + s.substring(1); }

    private static void calendar(Data d) {
        Calendar k = new GregorianCalendar();
        d.day = k.get(Calendar.DAY_OF_MONTH);
        d.month = k.get(Calendar.MONTH);
        d.year = k.get(Calendar.YEAR);
        d.dayOfYear = k.get(Calendar.DAY_OF_YEAR);
        d.daysInYear = k.getActualMaximum(Calendar.DAY_OF_YEAR);
        d.daysInMonth = k.getActualMaximum(Calendar.DAY_OF_MONTH);
        d.monthName = L.months()[d.month];
        d.weekdays = L.letters();
        d.weekday = weekday(k);
        d.weekdayName = L.weekdays()[k.get(Calendar.DAY_OF_WEEK) - 1];
        d.monthOf = format("d MMMM", k.getTime()).replaceAll("^\\d+ ", "");
        k.set(Calendar.DAY_OF_MONTH, 1);
        d.firstColumn = (k.get(Calendar.DAY_OF_WEEK) + 5) % 7;
    }

    private static String weekday(Calendar k) {
        return L.shortDays()[k.get(Calendar.DAY_OF_WEEK) - 1];
    }

    /** Days between two dates, whatever the daylight saving time does. */
    static int daysUntil(int year, int month, int day) {
        Calendar now = new GregorianCalendar();
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Calendar a = new GregorianCalendar(utc), b = new GregorianCalendar(utc);
        a.clear();
        b.clear();
        a.set(now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH));
        b.set(year, month, day);
        return (int) Math.round((b.getTimeInMillis() - a.getTimeInMillis()) / 86400000.0);
    }

    private static void countdown(Data d, SharedPreferences p, int id) {
        int packed = p.getInt("date_" + id, 0);
        d.event = p.getString("event_" + id, L.t("до Нового года"));
        if (packed == 0) d.daysLeft = daysUntil(new GregorianCalendar().get(Calendar.YEAR) + 1, 0, 1);
        else d.daysLeft = daysUntil(packed / 10000, packed / 100 % 100, packed % 100);
    }

    private static void battery(Context c, Data d) {
        Intent i = c.getApplicationContext().registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return;
        int scale = Math.max(1, i.getIntExtra(BatteryManager.EXTRA_SCALE, 100));
        d.battery = Math.round(100f * i.getIntExtra(BatteryManager.EXTRA_LEVEL, 50) / scale);
        int status = i.getIntExtra(BatteryManager.EXTRA_STATUS, 0);
        d.charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL;
        try {
            if (d.charging) {
                d.batteryNote = d.battery >= 100 ? L.t("Заряжен") : L.t("Заряжается");
                if (Build.VERSION.SDK_INT >= 28 && d.battery < 100) {
                    long ms = (Long) BatteryManager.class.getMethod("computeChargeTimeRemaining").invoke(c.getSystemService(Context.BATTERY_SERVICE));
                    if (ms > 0) d.batteryNote = L.t("до 100% ") + time(ms / 60000);
                }
            } else if (Build.VERSION.SDK_INT >= 31) {
                Object left = PowerManager.class.getMethod("getBatteryDischargePrediction").invoke(c.getSystemService(Context.POWER_SERVICE));
                if (left != null) d.batteryNote = L.t("ещё около ") + time((Long) left.getClass().getMethod("toMinutes").invoke(left));
            }
        } catch (Exception ignored) {
            // the phone cannot tell: only the percent is shown
        }
    }

    private static String time(long minutes) {
        return minutes < 60 ? Math.max(1, minutes) + L.t(" мин") : Math.round(minutes / 60f) + L.t(" ч");
    }

    private static void storage(Data d) {
        StatFs s = new StatFs(Environment.getDataDirectory().getPath());
        // The system partition is not visible here, so the size is rounded up to the one on the box: 32, 64, 128 GB.
        double gb = 1e9, seen = s.getTotalBytes() / gb, total = 8;
        while (total < seen) total *= 2;
        double used = total - s.getAvailableBytes() / gb;
        d.storage = (int) Math.round(100 * used / total);
        d.storageText = Math.round(used) + L.t(" из ") + Math.round(total) + L.t(" ГБ");
    }

    private static void ram(Context c, Data d) {
        ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo();
        ((ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(m);
        double gb = 1 << 30, used = (m.totalMem - m.availMem) / gb, total = m.totalMem / gb;
        d.ram = (int) Math.round(100 * used / total);
        d.ramText = String.format(L.locale(), L.t("%.1f из %.1f ГБ"), used, total);
    }

    private static void toggles(Context c, Data d) {
        d.torch = Actions.torch;
        try {
            d.wifi = ((WifiManager) c.getApplicationContext().getSystemService(Context.WIFI_SERVICE)).isWifiEnabled();
        } catch (Exception ignored) {
        }
        try {
            BluetoothAdapter b = BluetoothAdapter.getDefaultAdapter();
            d.bluetooth = b != null && b.isEnabled();
        } catch (Exception ignored) {
            // Android 12+ may ask for a permission: the button still opens the settings
        }
    }

    static void todo(SharedPreferences p, Data d, int id) {
        try {
            JSONArray a = new JSONArray(p.getString("todo_" + id, "[]"));
            d.todo = new String[a.length()];
            d.done = new boolean[a.length()];
            for (int i = 0; i < a.length(); i++) {
                d.todo[i] = a.getJSONObject(i).getString("t");
                d.done[i] = a.getJSONObject(i).optBoolean("d");
            }
        } catch (JSONException e) {
            d.todo = new String[0];
            d.done = new boolean[0];
        }
    }

    /** "2026-12-30T08:01" → 481 */
    private static int minutes(String iso) {
        int t = iso.indexOf('T');
        if (t < 0 || iso.length() < t + 6) return -1;
        return Integer.parseInt(iso.substring(t + 1, t + 3)) * 60 + Integer.parseInt(iso.substring(t + 4, t + 6));
    }

    private static void counter(SharedPreferences p, Data d, int id) {
        d.counterTitle = p.getString("countTitle_" + id, "");
        if (d.counterTitle.length() == 0) d.counterTitle = L.t("Стаканы воды");
        d.goal = p.getInt("countGoal_" + id, 8);
        d.count = counted(p, id);
    }

    /** With a daily counter, yesterday's taps do not count. */
    static int counted(SharedPreferences p, int id) {
        boolean daily = p.getBoolean("countDaily_" + id, true);
        if (daily && p.getInt("countDay_" + id, 0) != Widgets.today()) return 0;
        return p.getInt("count_" + id, 0);
    }

    static void addOne(SharedPreferences p, int id) {
        int n = Math.min(9999, counted(p, id) + 1);
        p.edit().putInt("count_" + id, n).putInt("countDay_" + id, Widgets.today()).apply();
    }

    static void saveTodo(SharedPreferences p, Data d, int id) {
        JSONArray a = new JSONArray();
        try {
            for (int i = 0; i < d.todo.length; i++) a.put(new JSONObject().put("t", d.todo[i]).put("d", d.done[i]));
        } catch (JSONException ignored) {
        }
        p.edit().putString("todo_" + id, a.toString()).apply();
    }

    private static void weather(SharedPreferences p, Data d) {
        d.city = p.getString("city", "");
        d.weatherNote = d.city.length() == 0 ? L.t("Нажми сюда") : L.t("Загружаю погоду…");
        String json = p.getString("weather", "");
        if (d.city.length() == 0) return;
        if (json.length() == 0) {
            if (p.getBoolean("weatherFailed", false)) d.weatherNote = L.t("Нет связи, нажми ещё раз");
            return;
        }
        try {
            JSONObject o = new JSONObject(json), now = o.getJSONObject("current"), day = o.getJSONObject("daily");
            d.temp = (int) Math.round(now.getDouble("temperature_2m"));
            d.code = now.getInt("weather_code");
            d.night = now.optInt("is_day", 1) == 0;
            JSONArray dates = day.getJSONArray("time"), codes = day.getJSONArray("weather_code");
            JSONArray max = day.getJSONArray("temperature_2m_max"), min = day.getJSONArray("temperature_2m_min");
            // A forecast loaded yesterday starts with yesterday: skip the days that are over.
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            int from = 0;
            while (from < dates.length() && dates.getString(from).compareTo(today) < 0) from++;
            int n = Math.min(5, dates.length() - from);
            d.codes = new int[n];
            d.max = new int[n];
            d.min = new int[n];
            d.days = new String[n];
            for (int i = 0; i < n; i++) {
                d.codes[i] = codes.getInt(from + i);
                d.max[i] = (int) Math.round(max.getDouble(from + i));
                d.min[i] = (int) Math.round(min.getDouble(from + i));
                String[] s = dates.getString(from + i).split("-");
                d.days[i] = weekday(new GregorianCalendar(Integer.parseInt(s[0]), Integer.parseInt(s[1]) - 1, Integer.parseInt(s[2])));
            }
            d.hasWeather = n > 0;
            if (!d.hasWeather) d.weatherNote = L.t("Прогноз устарел, нажми");
            // Sunrise and sunset come in the city's own time, so "now" is taken there too.
            JSONArray rise = day.optJSONArray("sunrise"), set = day.optJSONArray("sunset");
            if (d.hasWeather && rise != null && set != null && from < rise.length()) {
                d.sunrise = minutes(rise.getString(from));
                d.sunset = minutes(set.getString(from));
                long local = System.currentTimeMillis() + o.optLong("utc_offset_seconds", 0) * 1000L;
                d.sunNow = (int) (local / 60000L % 1440L);
            } else if (d.hasWeather) {
                d.weatherNote = L.t("Загружаю погоду…");
            }
        } catch (Exception e) {
            d.weatherNote = L.t("Не удалось загрузить");
        }
    }
}
