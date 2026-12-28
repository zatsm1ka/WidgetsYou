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
    private static final int[] DEFAULT = {0, 7, 35};

    private Cities() {}

    /** Index of the city in this row, 0..2. */
    static int row(android.content.Context c, int id, int row) {
        int i = Look.prefs(c).getInt("zone" + row + "_" + id, DEFAULT[row]);
        return i < 0 || i >= NAMES.length ? DEFAULT[row] : i;
    }
}
