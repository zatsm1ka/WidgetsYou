package com.zatsm1ka.widgetsyou;

import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.Looper;

/** Taps on widgets, the clock ticks of the app and system events such as a changed time zone. */
public class Actions extends BroadcastReceiver {
    static final int TICK = 1, MIDNIGHT = 2, TORCH = 3, WIFI = 4, BLUETOOTH = 5, VOLUME = 6, PREV = 7, PLAY = 8, NEXT = 9,
            WEATHER = 11, COUNT = 12, TODO = 20;
    static volatile boolean torch;

    static PendingIntent intent(Context c, int action, int kind, int id) {
        Intent i = new Intent(c, Actions.class).setData(Uri.parse("widgetsyou:" + action + "/" + kind + "/" + id));
        i.putExtra("action", action).putExtra("kind", kind).putExtra("id", id);
        return PendingIntent.getBroadcast(c, 0, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override
    public void onReceive(final Context c, Intent i) {
        int action = i.getIntExtra("action", 0), id = i.getIntExtra("id", 0);
        if (action == 0) {
            // time, time zone, language or a new version of the app
            L.reset();
            Widgets.updateAll(c);
            Widgets.schedule(c);
            if (Widgets.any(c, Kind.WEATHER, Kind.FORECAST, Kind.SUN)) WeatherJob.schedule(c);
            return;
        }
        try {
            run(c, action, id);
        } catch (RuntimeException e) {
            // An app without its settings page or a phone without a flash must not crash the widget.
        }
    }

    private void run(final Context c, int action, int id) {
        switch (action) {
            case TICK: case MIDNIGHT: Widgets.tick(c); break;
            case TORCH: torch(c); Widgets.update(c, Kind.TOGGLES); break;
            case WIFI: {
                WifiManager w = (WifiManager) c.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                w.setWifiEnabled(!w.isWifiEnabled());
                later(c);
                break;
            }
            case BLUETOOTH: {
                BluetoothAdapter b = BluetoothAdapter.getDefaultAdapter();
                if (b == null) break;
                if (b.isEnabled()) b.disable();
                else b.enable();
                later(c);
                break;
            }
            case VOLUME:
                ((AudioManager) c.getSystemService(Context.AUDIO_SERVICE)).adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI);
                break;
            case PREV: case PLAY: case NEXT: MediaService.press(c, action); break;
            case WEATHER: WeatherJob.now(c); break;
            case COUNT: Load.addOne(Look.prefs(c), id); Widgets.updateOne(c, Kind.COUNTER, id); break;
            default: {
                SharedPreferences p = Look.prefs(c);
                Data d = new Data();
                Load.todo(p, d, id);
                int n = action - TODO;
                if (n < 0 || n >= d.done.length) break;
                d.done[n] = !d.done[n];
                Load.saveTodo(p, d, id);
                Widgets.updateOne(c, Kind.TODO, id);
            }
        }
    }

    /** The radio needs a moment to switch. */
    private void later(final Context c) {
        final PendingResult r = goAsync();
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                Widgets.update(c, Kind.TOGGLES);
                r.finish();
            }
        }, 1800);
    }

    private static void torch(Context c) {
        CameraManager m = (CameraManager) c.getSystemService(Context.CAMERA_SERVICE);
        try {
            for (String camera : m.getCameraIdList()) {
                if (!Boolean.TRUE.equals(m.getCameraCharacteristics(camera).get(CameraCharacteristics.FLASH_INFO_AVAILABLE))) continue;
                m.setTorchMode(camera, !torch);
                torch = !torch;
                return;
            }
        } catch (Exception e) {
            torch = false;
        }
    }
}
