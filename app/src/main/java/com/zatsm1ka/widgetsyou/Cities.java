package com.zatsm1ka.widgetsyou;

/** Cities of the world clock: the zone keeps the offset and daylight saving right. */
final class Cities {
    static final String[] NAMES = {"Киев", "Варшава", "Берлин", "Прага", "Париж", "Рим", "Мадрид", "Лондон", "Лиссабон", "Амстердам", "Стокгольм",
            "Хельсинки", "Вильнюс", "Рига", "Таллин", "Кишинёв", "Бухарест", "Афины", "Стамбул", "Минск", "Москва", "Тбилиси", "Ереван", "Баку", "Дубай",
            "Ташкент", "Алматы", "Бишкек", "Екатеринбург", "Новосибирск", "Владивосток", "Дели", "Бангкок", "Пекин", "Сеул", "Токио", "Сидней",
            "Нью-Йорк", "Торонто", "Чикаго", "Денвер", "Лос-Анджелес", "Мехико", "Сан-Паулу", "Каир", "Иерусалим"};
    static final String[] ZONES = {"Europe/Kiev", "Europe/Warsaw", "Europe/Berlin", "Europe/Prague", "Europe/Paris", "Europe/Rome", "Europe/Madrid", "Europe/London",
            "Europe/Lisbon", "Europe/Amsterdam", "Europe/Stockholm", "Europe/Helsinki", "Europe/Vilnius", "Europe/Riga", "Europe/Tallinn", "Europe/Chisinau",
            "Europe/Bucharest", "Europe/Athens", "Europe/Istanbul", "Europe/Minsk", "Europe/Moscow", "Asia/Tbilisi", "Asia/Yerevan", "Asia/Baku", "Asia/Dubai",
            "Asia/Tashkent", "Asia/Almaty", "Asia/Bishkek", "Asia/Yekaterinburg", "Asia/Novosibirsk", "Asia/Vladivostok", "Asia/Kolkata", "Asia/Bangkok",
            "Asia/Shanghai", "Asia/Seoul", "Asia/Tokyo", "Australia/Sydney", "America/New_York", "America/Toronto", "America/Chicago", "America/Denver",
            "America/Los_Angeles", "America/Mexico_City", "America/Sao_Paulo", "Africa/Cairo", "Asia/Jerusalem"};
    private static final String[] EN = {"Kyiv", "Warsaw", "Berlin", "Prague", "Paris", "Rome", "Madrid", "London", "Lisbon", "Amsterdam", "Stockholm",
            "Helsinki", "Vilnius", "Riga", "Tallinn", "Chișinău", "Bucharest", "Athens", "Istanbul", "Minsk", "Moscow", "Tbilisi", "Yerevan", "Baku", "Dubai",
            "Tashkent", "Almaty", "Bishkek", "Yekaterinburg", "Novosibirsk", "Vladivostok", "Delhi", "Bangkok", "Beijing", "Seoul", "Tokyo", "Sydney",
            "New York", "Toronto", "Chicago", "Denver", "Los Angeles", "Mexico City", "São Paulo", "Cairo", "Jerusalem"};
    private static final String[] UK = {"Київ", "Варшава", "Берлін", "Прага", "Париж", "Рим", "Мадрид", "Лондон", "Лісабон", "Амстердам", "Стокгольм",
            "Гельсінкі", "Вільнюс", "Рига", "Таллінн", "Кишинів", "Бухарест", "Афіни", "Стамбул", "Мінськ", "Москва", "Тбілісі", "Єреван", "Баку", "Дубай",
            "Ташкент", "Алмати", "Бішкек", "Єкатеринбург", "Новосибірськ", "Владивосток", "Делі", "Бангкок", "Пекін", "Сеул", "Токіо", "Сідней",
            "Нью-Йорк", "Торонто", "Чикаго", "Денвер", "Лос-Анджелес", "Мехіко", "Сан-Паулу", "Каїр", "Єрусалим"};
    private static final int[] DEFAULT = {0, 7, 35};

    static String[] names() {
        int l = L.lang();
        return l == L.EN ? EN : l == L.UK ? UK : NAMES;
    }

    static String name(int i) { return names()[i]; }

    private Cities() {}

    /** Index of the city in this row, 0..2. */
    static int row(android.content.Context c, int id, int row) {
        int i = Look.prefs(c).getInt("zone" + row + "_" + id, DEFAULT[row]);
        return i < 0 || i >= NAMES.length ? DEFAULT[row] : i;
    }
}
