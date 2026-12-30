package com.zatsm1ka.widgetsyou;

/** The widgets. The numbers are stored in the settings of placed widgets: never reorder them. */
final class Kind {
    static final int DIGITAL = 1, COOKIE = 2, CLOCK_DATE = 3, WORLD = 4, DATE = 5, MONTH = 6, COUNTDOWN = 7, YEAR = 8,
            RING = 9, WAVE = 10, STORAGE = 11, RAM = 12, TOGGLES = 13, WEATHER = 14, FORECAST = 15,
            PLAYER = 16, NOTE = 17, TODO = 18, SEARCH = 19, PHOTO = 20, SUN = 21, COUNTER = 22, COUNT = 22;

    /** Smallest drawing size: a wider or taller widget gives more room, never a stretched picture. */
    static final float[][] SIZE = {null, {440, 440}, {440, 440}, {860, 210}, {440, 440}, {440, 440}, {440, 440}, {440, 440}, {860, 210},
            {440, 440}, {440, 440}, {420, 210}, {420, 210}, {860, 210}, {860, 210}, {860, 420}, {860, 400}, {440, 440}, {440, 440}, {860, 170}, {440, 440}, {440, 440}, {440, 440}};

    private Kind() {}

    static boolean isWide(int kind) { return SIZE[kind][0] > 500; }
}
