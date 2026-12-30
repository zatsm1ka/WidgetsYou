package com.zatsm1ka.widgetsyou;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** Loads the forecast from Open-Meteo once an hour: no account and no key, only the coordinates of the chosen city are sent. */
public class WeatherJob extends JobService {
    private static final int HOURLY = 1, NOW = 2;

    static void schedule(Context c) {
        JobScheduler j = scheduler(c);
        boolean planned = false;
        for (JobInfo i : j.getAllPendingJobs()) planned |= i.getId() == HOURLY;
        if (!planned) {
            j.schedule(new JobInfo.Builder(HOURLY, new ComponentName(c, WeatherJob.class))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPeriodic(60 * 60 * 1000).build());
        }
        if (Look.prefs(c).getString("weather", "").length() == 0) now(c);
    }

    static void now(Context c) {
        if (Look.prefs(c).getString("city", "").length() == 0) return;
        scheduler(c).schedule(new JobInfo.Builder(NOW, new ComponentName(c, WeatherJob.class))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setOverrideDeadline(3000).build());
    }

    static void cancel(Context c) { scheduler(c).cancel(HOURLY); }

    private static JobScheduler scheduler(Context c) { return (JobScheduler) c.getSystemService(Context.JOB_SCHEDULER_SERVICE); }

    @Override
    public boolean onStartJob(final JobParameters params) {
        final Context c = getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean ok = load(c);
                Widgets.update(c, Kind.WEATHER, Kind.FORECAST, Kind.SUN);
                jobFinished(params, !ok && params.getJobId() == NOW);
            }
        }).start();
        return true;
    }

    @Override
    public boolean onStopJob(JobParameters params) { return true; }

    private static boolean load(Context c) {
        SharedPreferences p = Look.prefs(c);
        String place = p.getString("place", "");
        if (place.length() == 0) return true;
        try {
            String s = get("https://api.open-meteo.com/v1/forecast?" + place
                    + "&current=temperature_2m,weather_code,is_day&daily=weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset&timezone=auto&forecast_days=7");
            new JSONObject(s).getJSONObject("daily");
            // The city may have been changed while the forecast was loading.
            if (place.equals(p.getString("place", ""))) p.edit().putString("weather", s).putBoolean("weatherFailed", false).apply();
            return true;
        } catch (Exception e) {
            p.edit().putBoolean("weatherFailed", true).apply();
            return false;
        }
    }

    static String get(String url) throws IOException {
        HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
        h.setConnectTimeout(10000);
        h.setReadTimeout(10000);
        try {
            if (h.getResponseCode() != 200) throw new IOException("HTTP " + h.getResponseCode());
            InputStream in = h.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            for (int n; (n = in.read(b)) > 0; ) {
                out.write(b, 0, n);
                if (out.size() > 1 << 20) throw new IOException("too long");
            }
            return out.toString("UTF-8");
        } finally {
            h.disconnect();
        }
    }
}
