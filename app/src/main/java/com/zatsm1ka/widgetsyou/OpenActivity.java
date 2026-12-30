package com.zatsm1ka.widgetsyou;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.provider.Settings;
import android.widget.Toast;

/** Opens a system screen from a widget. ROMs differ, so each screen has a spare one. Has no window of its own. */
public class OpenActivity extends Activity {
    static final int CLOCK = 1, CALENDAR = 2, STORAGE = 3, SEARCH = 4, VOICE = 5, WIFI = 6, BLUETOOTH = 7;

    static PendingIntent intent(Context c, int what) {
        Intent i = new Intent(c, OpenActivity.class).putExtra("what", what).setData(Uri.parse("widgetsyou:open/" + what));
        return PendingIntent.getActivity(c, 0, i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Intent[] ways;
        switch (getIntent().getIntExtra("what", 0)) {
            case CLOCK: ways = new Intent[]{new Intent(AlarmClock.ACTION_SHOW_ALARMS)}; break;
            case CALENDAR: ways = new Intent[]{new Intent(Intent.ACTION_VIEW, Uri.parse("content://com.android.calendar/time/" + System.currentTimeMillis())),
                    Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)}; break;
            case STORAGE: ways = new Intent[]{new Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS), new Intent(Settings.ACTION_SETTINGS)}; break;
            case SEARCH: ways = new Intent[]{new Intent("android.search.action.GLOBAL_SEARCH"), new Intent(Intent.ACTION_WEB_SEARCH),
                    Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER)}; break;
            case VOICE: ways = new Intent[]{new Intent(Intent.ACTION_VOICE_COMMAND), new Intent("android.speech.action.WEB_SEARCH")}; break;
            case WIFI: ways = new Intent[]{new Intent("android.settings.panel.action.WIFI"), new Intent(Settings.ACTION_WIFI_SETTINGS)}; break;
            default: ways = new Intent[]{new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)};
        }
        boolean opened = false;
        for (Intent i : ways) {
            try {
                startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                opened = true;
                break;
            } catch (RuntimeException e) {
                // no such screen on this phone, try the next one
            }
        }
        if (!opened) Toast.makeText(this, L.t("На телефоне нет подходящего приложения"), Toast.LENGTH_SHORT).show();
        finish();
    }
}
