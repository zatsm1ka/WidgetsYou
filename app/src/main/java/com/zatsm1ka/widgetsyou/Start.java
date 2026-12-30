package com.zatsm1ka.widgetsyou;

import android.app.Application;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.Looper;

/** A new wallpaper or a dark theme reaches the widgets at once while the app is in memory; otherwise the next tick does it. */
public class Start extends Application {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable look = new Runnable() {
        @Override
        public void run() {
            if (Look.prefs(Start.this).getInt("lookHash", 0) != Look.hash(Start.this)) Widgets.updateAll(Start.this);
        }
    };

    @Override
    public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        // the system reports one change several times
        handler.removeCallbacks(look);
        handler.postDelayed(look, 600);
    }
}
