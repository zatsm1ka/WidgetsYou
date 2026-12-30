package com.zatsm1ka.widgetsyou;

import android.graphics.Bitmap;

/** Everything a picture of a widget depends on besides the colors and the size. */
final class Data {
    int day = 1, month, year = 2026, dayOfYear = 1, daysInYear = 365, daysInMonth = 31, firstColumn;
    String monthName = "", weekday = "", weekdayName = "", monthOf = "";
    String[] weekdays = L.letters();
    int battery = 50;
    boolean charging;
    String batteryNote = "";
    int storage, ram;
    String storageText = "", ramText = "";
    boolean torch, wifi, bluetooth;
    int daysLeft;
    String event = "";
    /** Empty until a city is chosen and the forecast is loaded. */
    String city = "", weatherNote = "";
    int temp, code;
    boolean night, hasWeather;
    int[] codes = new int[0], max = new int[0], min = new int[0];
    String[] days = new String[0];
    String title = "", artist = "";
    boolean playing;
    float progress = -1;
    Bitmap cover;
    String note = "", noteDate = "";
    String[] todo = new String[0];
    boolean[] done = new boolean[0];
    Bitmap photo;
    int shape;
    /** Minutes of the day in the city of the weather, -1 when unknown. */
    int sunrise = -1, sunset = -1, sunNow = -1;
    String counterTitle = "";
    int count, goal;
}
