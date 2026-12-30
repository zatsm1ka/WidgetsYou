package com.zatsm1ka.widgetsyou;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

/** One class per widget, because the launcher lists classes. All the work is in Widgets. */
public final class Providers {
    static final Class<?>[] CLASSES = {null, Digital.class, Cookie.class, ClockDate.class, World.class, DateShape.class, Month.class, Countdown.class, Year.class, Ring.class, Wave.class, Storage.class, Ram.class, Toggles.class, Weather.class, Forecast.class, Player.class, Note.class, Todo.class, Search.class, Photo.class, Sun.class, Counter.class};

    private Providers() {}

    public abstract static class Base extends AppWidgetProvider {
        private final int kind;

        Base(int kind) { this.kind = kind; }

        @Override
        public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
            for (int id : ids) Widgets.updateOne(c, kind, id);
            Widgets.schedule(c);
            if (kind == Kind.WEATHER || kind == Kind.FORECAST || kind == Kind.SUN) WeatherJob.schedule(c);
        }

        @Override
        public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { Widgets.updateOne(c, kind, id); }

        @Override
        public void onDeleted(Context c, int[] ids) {
            SharedPreferences.Editor e = Look.prefs(c).edit();
            for (int id : ids) {
                for (String key : new String[]{"note_", "noteDate_", "todo_", "event_", "date_", "shape_", "zone0_", "zone1_", "zone2_", "count_", "countDay_", "countTitle_", "countGoal_", "countDaily_"}) e.remove(key + id);
                Load.photo(c, id).delete();
            }
            e.apply();
        }

        @Override
        public void onDisabled(Context c) {
            Widgets.schedule(c);
            if (!Widgets.any(c, Kind.WEATHER, Kind.FORECAST, Kind.SUN)) WeatherJob.cancel(c);
        }
    }

    public static class Digital extends Base { public Digital() { super(1); } }

    public static class Cookie extends Base { public Cookie() { super(2); } }

    public static class ClockDate extends Base { public ClockDate() { super(3); } }

    public static class World extends Base { public World() { super(4); } }

    public static class DateShape extends Base { public DateShape() { super(5); } }

    public static class Month extends Base { public Month() { super(6); } }

    public static class Countdown extends Base { public Countdown() { super(7); } }

    public static class Year extends Base { public Year() { super(8); } }

    public static class Ring extends Base { public Ring() { super(9); } }

    public static class Wave extends Base { public Wave() { super(10); } }

    public static class Storage extends Base { public Storage() { super(11); } }

    public static class Ram extends Base { public Ram() { super(12); } }

    public static class Toggles extends Base { public Toggles() { super(13); } }

    public static class Weather extends Base { public Weather() { super(14); } }

    public static class Forecast extends Base { public Forecast() { super(15); } }

    public static class Player extends Base { public Player() { super(16); } }

    public static class Note extends Base { public Note() { super(17); } }

    public static class Todo extends Base { public Todo() { super(18); } }

    public static class Search extends Base { public Search() { super(19); } }

    public static class Photo extends Base { public Photo() { super(20); } }

    public static class Sun extends Base { public Sun() { super(21); } }

    public static class Counter extends Base { public Counter() { super(22); } }
}
