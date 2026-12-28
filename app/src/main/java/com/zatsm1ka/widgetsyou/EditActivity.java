package com.zatsm1ka.widgetsyou;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;

/** Settings of one placed widget. Opens by a tap on it. */
public class EditActivity extends Activity {
    private int kind, id;
    private Ui ui;
    private SharedPreferences prefs;
    private LinearLayout body;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        kind = getIntent().getIntExtra("kind", 0);
        id = getIntent().getIntExtra("id", 0);
        prefs = Look.prefs(this);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (kind == Kind.PLAYER) {
            Widgets.update(this, Kind.PLAYER);
            show();
        }
    }

    private void show() {
        ui = new Ui(this);
        ViewGroup[] outer = new ViewGroup[1];
        body = ui.screen(true, outer);
        switch (kind) {
            case Kind.NOTE: note(); break;
            case Kind.TODO: todo(); break;
            case Kind.COUNTDOWN: countdown(); break;
            case Kind.WORLD: world(); break;
            case Kind.WEATHER: case Kind.FORECAST: weather(); break;
            case Kind.PHOTO: photo(); break;
            case Kind.PLAYER: player(); break;
            default: finish(); return;
        }
        setContentView(outer[0]);
    }

    private void save(View.OnClickListener click) { body.addView(ui.button("Сохранить", true, click), Ui.gap(ui.px(18))); }

    private void done() {
        Widgets.updateOne(this, kind, id);
        finish();
    }

    private void note() {
        body.addView(ui.title("Заметка"));
        final EditText e = ui.field("Что записать?", prefs.getString("note_" + id, ""), 6);
        body.addView(e, Ui.gap(ui.px(8)));
        save(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String s = e.getText().toString().trim();
                String date = s.length() == 0 ? "" : new SimpleDateFormat("d MMMM", Load.RU).format(new Date());
                prefs.edit().putString("note_" + id, s).putString("noteDate_" + id, date).apply();
                done();
            }
        });
    }

    private void todo() {
        body.addView(ui.title("Список дел"));
        final Data d = new Data();
        Load.todo(prefs, d, id);
        StringBuilder b = new StringBuilder();
        for (String s : d.todo) b.append(b.length() == 0 ? "" : "\n").append(s);
        final EditText e = ui.field("Молоко\nПозвонить маме", b.toString(), 6);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        body.addView(e, Ui.gap(ui.px(8)));
        TextView t = ui.text("Каждое дело с новой строки. На виджете видно первые четыре, нажми на дело, чтобы отметить его.", 14, ui.onPage(), false);
        t.setPadding(ui.px(4), ui.px(10), ui.px(4), 0);
        body.addView(t);
        save(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                HashMap<String, Boolean> old = new HashMap<>();
                for (int i = 0; i < d.todo.length; i++) old.put(d.todo[i], d.done[i]);
                ArrayList<String> lines = new ArrayList<>();
                for (String s : e.getText().toString().split("\n")) if (s.trim().length() > 0) lines.add(s.trim());
                d.todo = lines.toArray(new String[0]);
                d.done = new boolean[d.todo.length];
                for (int i = 0; i < d.todo.length; i++) d.done[i] = Boolean.TRUE.equals(old.get(d.todo[i]));
                Load.saveTodo(prefs, d, id);
                done();
            }
        });
    }

    private void countdown() {
        body.addView(ui.title("Обратный отсчёт"));
        final EditText e = ui.field("до отпуска", prefs.getString("event_" + id, "до Нового года"), 1);
        body.addView(e, Ui.gap(ui.px(8)));
        int packed = prefs.getInt("date_" + id, 0);
        if (packed == 0) packed = (new GregorianCalendar().get(Calendar.YEAR) + 1) * 10000 + 1;
        final int year = packed / 10000, month = packed / 100 % 100, day = packed % 100;
        LinearLayout c = ui.card(body);
        final DatePicker date = new DatePicker(this);
        date.init(year, month, day, null);
        c.addView(date);
        save(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                date.clearFocus();
                prefs.edit().putString("event_" + id, e.getText().toString().trim())
                        .putInt("date_" + id, date.getYear() * 10000 + date.getMonth() * 100 + date.getDayOfMonth()).apply();
                done();
            }
        });
    }

    private void world() {
        body.addView(ui.title("Мировое время"));
        for (int i = 0; i < 3; i++) {
            final int row = i;
            body.addView(ui.button(Cities.NAMES[Cities.row(this, id, i)], i == 0, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    new AlertDialog.Builder(EditActivity.this).setItems(Cities.NAMES, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int n) {
                            prefs.edit().putInt("zone" + row + "_" + id, n).apply();
                            Widgets.updateOne(EditActivity.this, kind, id);
                            show();
                        }
                    }).show();
                }
            }), Ui.gap(ui.px(10)));
        }
        TextView t = ui.text("Нажми на город, чтобы заменить его.", 14, ui.onPage(), false);
        t.setPadding(ui.px(4), ui.px(12), ui.px(4), 0);
        body.addView(t);
    }

    // --- Weather

    private void weather() {
        body.addView(ui.title("Город для погоды"));
        final EditText e = ui.field("Название города", "", 1);
        e.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        body.addView(e, Ui.gap(ui.px(8)));
        final LinearLayout found = ui.column();
        final TextView find = ui.button("Найти", true, new View.OnClickListener() {
            @Override
            public void onClick(View v) { search(e.getText().toString().trim(), found); }
        });
        e.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int action, android.view.KeyEvent event) {
                find.performClick();
                return true;
            }
        });
        body.addView(find, Ui.gap(ui.px(12)));
        body.addView(found);
        TextView t = ui.text("Геолокация не нужна: отправляются только координаты выбранного города. Погода обновляется раз в час, по нажатию на виджет — сразу.", 14, ui.onPage(), false);
        t.setPadding(ui.px(4), ui.px(16), ui.px(4), 0);
        body.addView(t);
    }

    private void message(LinearLayout to, String s) {
        to.removeAllViews();
        TextView t = ui.text(s, 16, ui.onPage(), false);
        t.setPadding(ui.px(4), ui.px(16), ui.px(4), 0);
        to.addView(t);
    }

    private void search(final String name, final LinearLayout found) {
        if (name.length() < 2) return;
        message(found, "Ищу…");
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONArray a = null;
                try {
                    String s = WeatherJob.get("https://geocoding-api.open-meteo.com/v1/search?count=6&language=ru&name=" + URLEncoder.encode(name, "UTF-8"));
                    a = new JSONObject(s).optJSONArray("results");
                    if (a == null) a = new JSONArray();
                } catch (Exception ignored) {
                    // a stays null: no connection
                }
                final JSONArray result = a;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!isFinishing()) results(result, found);
                    }
                });
            }
        }).start();
    }

    private void results(JSONArray a, LinearLayout found) {
        if (a == null || a.length() == 0) {
            message(found, a == null ? "Нет связи. Проверь интернет и попробуй ещё раз." : "Ничего не нашлось. Проверь название.");
            return;
        }
        found.removeAllViews();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            if (o == null) continue;
            final String city = o.optString("name");
            final String place = "latitude=" + o.optDouble("latitude") + "&longitude=" + o.optDouble("longitude");
            String where = o.optString("admin1"), country = o.optString("country");
            String label = city + (where.length() > 0 && !where.equals(city) ? ", " + where : "") + (country.length() > 0 ? ", " + country : "");
            found.addView(ui.button(label, false, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    prefs.edit().putString("city", city).putString("place", place).remove("weather").remove("weatherFailed").apply();
                    WeatherJob.now(EditActivity.this);
                    WeatherJob.schedule(EditActivity.this);
                    Widgets.update(EditActivity.this, Kind.WEATHER, Kind.FORECAST);
                    finish();
                }
            }), Ui.gap(ui.px(10)));
        }
    }

    // --- Photo

    private void photo() {
        body.addView(ui.title("Фото в фигуре"));
        body.addView(ui.button(Load.photo(this, id).exists() ? "Заменить фото" : "Выбрать фото", true, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"), 1);
                } catch (RuntimeException e) {
                    toast("На телефоне нет приложения для выбора фото");
                }
            }
        }), Ui.gap(ui.px(8)));
        LinearLayout c = ui.card(body);
        ui.section(c, "Фигура");
        ui.chips(c, new String[]{"Печенька", "Капля", "Круг", "Карточка"}, prefs.getInt("shape_" + id, 0), new Ui.Pick() {
            @Override
            public void pick(int n) {
                prefs.edit().putInt("shape_" + id, n).apply();
                Widgets.updateOne(EditActivity.this, kind, id);
                show();
            }
        });
        body.addView(ui.button("Готово", false, new View.OnClickListener() {
            @Override
            public void onClick(View v) { finish(); }
        }), Ui.gap(ui.px(18)));
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (result != RESULT_OK || data == null || data.getData() == null) return;
        final Uri uri = data.getData();
        new Thread(new Runnable() {
            @Override
            public void run() {
                final boolean ok = copy(uri);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!ok) toast("Не получилось открыть это фото");
                        Widgets.updateOne(EditActivity.this, kind, id);
                        if (!isFinishing()) show();
                    }
                });
            }
        }).start();
    }

    /** A small copy of the photo: the widget works even if the original is deleted. */
    private boolean copy(Uri uri) {
        File file = Load.photo(this, id), temp = new File(getFilesDir(), "photo.tmp");
        try {
            InputStream in = getContentResolver().openInputStream(uri);
            OutputStream out = new FileOutputStream(temp);
            byte[] b = new byte[16384];
            for (int n; (n = in.read(b)) > 0; ) out.write(b, 0, n);
            in.close();
            out.close();
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(temp.getPath(), o);
            int side = Math.max(o.outWidth, o.outHeight);
            o.inJustDecodeBounds = false;
            o.inSampleSize = 1;
            while (side / o.inSampleSize > 1600) o.inSampleSize *= 2;
            Bitmap p = BitmapFactory.decodeFile(temp.getPath(), o);
            if (p == null) return false;
            Matrix m = new Matrix();
            float k = Math.min(1, 900f / Math.max(p.getWidth(), p.getHeight()));
            m.setScale(k, k);
            int turn = new ExifInterface(temp.getPath()).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1);
            m.postRotate(turn == ExifInterface.ORIENTATION_ROTATE_90 ? 90 : turn == ExifInterface.ORIENTATION_ROTATE_180 ? 180 : turn == ExifInterface.ORIENTATION_ROTATE_270 ? 270 : 0);
            p = Bitmap.createBitmap(p, 0, 0, p.getWidth(), p.getHeight(), m, true);
            OutputStream save = new FileOutputStream(file);
            boolean ok = p.compress(Bitmap.CompressFormat.JPEG, 90, save);
            save.close();
            return ok;
        } catch (Exception | OutOfMemoryError e) {
            return false;
        } finally {
            temp.delete();
        }
    }

    // --- Player

    private void player() {
        boolean on = MediaService.allowed(this);
        body.addView(ui.title("Плеер"));
        LinearLayout c = ui.card(body);
        ui.section(c, on ? "Доступ есть" : "Нужен доступ к уведомлениям");
        ui.hint(c, on ? "Включи музыку, и она появится на виджете."
                : "Android показывает играющую песню только приложениям с этим доступом. Сами уведомления WidgetsYou не читает и никуда не отправляет.\n\nЕсли переключатель серый: Настройки → Приложения → WidgetsYou → три точки → «Разрешить ограниченные настройки».");
        body.addView(ui.button(on ? "Готово" : "Открыть настройки доступа", true, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (MediaService.allowed(EditActivity.this)) {
                    finish();
                    return;
                }
                try {
                    startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
                } catch (RuntimeException e) {
                    toast("Прошивка не даёт открыть эти настройки");
                }
            }
        }), Ui.gap(ui.px(18)));
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
