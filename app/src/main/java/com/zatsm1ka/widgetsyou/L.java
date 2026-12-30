package com.zatsm1ka.widgetsyou;

import android.content.Context;

import java.util.HashMap;
import java.util.Locale;

/**
 * Languages: Russian, Ukrainian and English. The code keeps the Russian text, this class gives it in the chosen language.
 * Automatic means the language of the phone: Ukrainian for Ukrainian, Russian for Russian and Belarusian, English for the rest.
 */
final class L {
    static final int AUTO = 0, RU = 1, UK = 2, EN = 3;
    private static Context app;
    private static volatile int cached = -1;
    private static final HashMap<String, String[]> MAP = new HashMap<>();

    private L() {}

    static void use(Context c) {
        if (app == null && c != null) app = c.getApplicationContext();
    }

    static int choice(Context c) { return Look.prefs(c).getInt("lang", AUTO); }

    static void choose(Context c, int lang) {
        Look.prefs(c).edit().putInt("lang", lang).apply();
        cached = -1;
    }

    /** The phone's language changed. */
    static void reset() { cached = -1; }

    static int lang() {
        int v = cached;
        if (v >= 0) return v;
        v = app == null ? AUTO : choice(app);
        if (v == AUTO) {
            String l = Locale.getDefault().getLanguage();
            v = "uk".equals(l) ? UK : "ru".equals(l) || "be".equals(l) ? RU : EN;
        }
        cached = v;
        return v;
    }

    static Locale locale() {
        int l = lang();
        return l == UK ? new Locale("uk") : l == EN ? Locale.ENGLISH : new Locale("ru");
    }

    static String code() {
        int l = lang();
        return l == UK ? "uk" : l == EN ? "en" : "ru";
    }

    static String t(String ru) {
        int l = lang();
        if (l == RU) return ru;
        String[] v = MAP.get(ru);
        return v == null ? ru : v[l == EN ? 0 : 1];
    }

    private static String[] pick(String[] ru, String[] en, String[] uk) {
        int l = lang();
        return l == EN ? en : l == UK ? uk : ru;
    }

    /** Nominative, for a calendar title. */
    static String[] months() {
        return pick(new String[]{"Январь", "Февраль", "Март", "Апрель", "Май", "Июнь", "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"},
                new String[]{"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"},
                new String[]{"Січень", "Лютий", "Березень", "Квітень", "Травень", "Червень", "Липень", "Серпень", "Вересень", "Жовтень", "Листопад", "Грудень"});
    }

    /** From Sunday, like Calendar.DAY_OF_WEEK. */
    static String[] weekdays() {
        return pick(new String[]{"Воскресенье", "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота"},
                new String[]{"Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"},
                new String[]{"Неділя", "Понеділок", "Вівторок", "Середа", "Четвер", "П’ятниця", "Субота"});
    }

    /** From Sunday. */
    static String[] shortDays() {
        return pick(new String[]{"Вс", "Пн", "Вт", "Ср", "Чт", "Пт", "Сб"},
                new String[]{"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"},
                new String[]{"Нд", "Пн", "Вт", "Ср", "Чт", "Пт", "Сб"});
    }

    /** From Monday, the columns of the month. */
    static String[] letters() {
        return pick(new String[]{"П", "В", "С", "Ч", "П", "С", "В"},
                new String[]{"M", "T", "W", "T", "F", "S", "S"},
                new String[]{"П", "В", "С", "Ч", "П", "С", "Н"});
    }

    static String days(int n) {
        int a = Math.abs(n) % 100, b = a % 10;
        int l = lang();
        if (l == EN) return Math.abs(n) == 1 ? "day" : "days";
        boolean many = a > 10 && a < 20 || b == 0 || b > 4;
        if (l == UK) return many ? "днів" : b == 1 ? "день" : "дні";
        return many ? "дней" : b == 1 ? "день" : "дня";
    }

    private static void put(String ru, String en, String uk) { MAP.put(ru, new String[]{en, uk}); }

    static {
        // widget names
        put("Цифровые часы", "Digital clock", "Цифровий годинник");
        put("Часы-печенька", "Cookie clock", "Годинник-печиво");
        put("Часы с датой", "Clock with date", "Годинник з датою");
        put("Мировое время", "World clock", "Світовий час");
        put("Дата в фигуре", "Date in a shape", "Дата у фігурі");
        put("Календарь на месяц", "Month calendar", "Календар на місяць");
        put("Обратный отсчёт", "Countdown", "Зворотний відлік");
        put("Прогресс года", "Year progress", "Прогрес року");
        put("Батарея-кольцо", "Battery ring", "Батарея-кільце");
        put("Батарея-волна", "Battery wave", "Батарея-хвиля");
        put("Память", "Storage", "Пам’ять");
        put("Оперативка", "RAM", "Оперативна пам’ять");
        put("Быстрые кнопки", "Quick buttons", "Швидкі кнопки");
        put("Погода сейчас", "Weather now", "Погода зараз");
        put("Прогноз на 5 дней", "5-day forecast", "Прогноз на 5 днів");
        put("Плеер", "Player", "Плеєр");
        put("Заметка", "Note", "Нотатка");
        put("Список дел", "To-do list", "Список справ");
        put("Поиск", "Search", "Пошук");
        put("Фото в фигуре", "Photo in a shape", "Фото у фігурі");
        put("Восход и закат", "Sunrise and sunset", "Схід і захід сонця");
        put("Счётчик", "Counter", "Лічильник");

        // app
        put("Виджеты", "Widgets", "Віджети");
        put("Цвета", "Colors", "Кольори");
        put("Время", "Time", "Час");
        put("Телефон", "Phone", "Телефон");
        put("Погода", "Weather", "Погода");
        put("На каждый день", "Every day", "На кожен день");
        put("Нажми на виджет, чтобы добавить его на экран.", "Tap a widget to add it to the home screen.", "Натисни на віджет, щоб додати його на екран.");
        put("Удержи палец на домашнем экране, открой «Виджеты» и найди WidgetsYou.", "Long-press the home screen, open “Widgets” and find WidgetsYou.", "Утримуй палець на головному екрані, відкрий «Віджети» і знайди WidgetsYou.");
        put("Удержи палец на домашнем экране → Виджеты → WidgetsYou", "Long-press the home screen → Widgets → WidgetsYou", "Утримуй палець на головному екрані → Віджети → WidgetsYou");
        put("О приложении", "About", "Про застосунок");
        put("Версия ", "Version ", "Версія ");
        put(", сделал zatsm1ka. Код открыт: github.com/zatsm1ka/WidgetsYou\n\nПогода: Open-Meteo.com. Значки: Material Symbols от Google.",
                ", made by zatsm1ka. Open source: github.com/zatsm1ka/WidgetsYou\n\nWeather: Open-Meteo.com. Icons: Material Symbols by Google.",
                ", зробив zatsm1ka. Код відкритий: github.com/zatsm1ka/WidgetsYou\n\nПогода: Open-Meteo.com. Значки: Material Symbols від Google.");
        put("Язык", "Language", "Мова");
        put("Авто", "Auto", "Авто");
        put("Добавить: ", "Add: ", "Додати: ");
        put("Откуда брать цвет", "Where the color comes from", "Звідки брати колір");
        put("Как в системе", "System", "Як у системі");
        put("По обоям", "Wallpaper", "За шпалерами");
        put("Свой", "Custom", "Свій");
        put("Цвета системы есть на Android 12 и новее. Попробуй «По обоям».", "System colors need Android 12 or newer. Try “Wallpaper”.", "Кольори системи є на Android 12 і новіших. Спробуй «За шпалерами».");
        put("Цвета обоев доступны с Android 8.1. Выбери свой цвет.", "Wallpaper colors need Android 8.1. Pick your own color.", "Кольори шпалер доступні з Android 8.1. Обери свій колір.");
        put("Та же палитра, что у шторки и настроек телефона. На прошивках, близких к AOSP, она меняется вместе с обоями.",
                "The same palette as the quick settings and the phone's settings. On firmware close to AOSP it follows the wallpaper.",
                "Та сама палітра, що й у шторці та налаштуваннях телефона. На прошивках, близьких до AOSP, вона змінюється разом зі шпалерами.");
        put("Приложение само берёт главный цвет обоев. Подходит, если прошивка не меняет цвета системы.",
                "The app takes the main color of the wallpaper itself. Good when the firmware doesn't change system colors.",
                "Застосунок сам бере головний колір шпалер. Підходить, якщо прошивка не змінює кольори системи.");
        put("Цвет выбираешь ты, ниже.", "You pick the color below.", "Колір обираєш ти, нижче.");
        put("Тема", "Theme", "Тема");
        put("Светлая", "Light", "Світла");
        put("Тёмная", "Dark", "Темна");
        put("Настроить подробно", "Fine-tune", "Налаштувати детально");
        put("Главный", "Main", "Головний");
        put("Карточки", "Cards", "Картки");
        put("Акцент", "Accent", "Акцент");
        put("Часы, кнопки, полоски и выделения.", "Clocks, buttons, bars and highlights.", "Годинники, кнопки, смужки й виділення.");
        put("Фон виджетов. Текст на нём сам станет светлым или тёмным.", "Widget background. Text on it turns light or dark by itself.", "Фон віджетів. Текст на ньому сам стане світлим або темним.");
        put("Дата в фигуре, заметка и мелкие детали.", "Date in a shape, note and small details.", "Дата у фігурі, нотатка й дрібні деталі.");
        put("Прозрачность карточек", "Card transparency", "Прозорість карток");
        put("Без фона", "No background", "Без фону");
        put("Текст ляжет прямо на обои, с лёгкой тенью. Выбери виджеты:", "Text lies right on the wallpaper, with a soft shadow. Pick the widgets:", "Текст ляже просто на шпалери, з легкою тінню. Вибери віджети:");
        put("Часы", "Clock", "Годинник");
        put("Месяц", "Month", "Місяць");
        put("Год", "Year", "Рік");
        put("Прогноз", "Forecast", "Прогноз");
        put("Сбросить все цвета", "Reset all colors", "Скинути всі кольори");
        put("Автоматически", "Automatic", "Автоматично");
        put("Свой цвет", "Custom color", "Свій колір");
        put("Цвет ", "Color ", "Колір ");
        put("Код цвета (HEX)", "Color code (HEX)", "Код кольору (HEX)");
        put("Выбор цвета", "Color picker", "Вибір кольору");
        put("Обои", "Wallpaper", "Шпалери");
        put("Иконки", "Icons", "Іконки");
        put("Готово", "Done", "Готово");
        put("На телефоне нет подходящего приложения", "No app on the phone can open this", "На телефоні немає відповідного застосунку");

        // editing
        put("Сохранить", "Save", "Зберегти");
        put("Что записать?", "What to write down?", "Що записати?");
        put("Молоко\nПозвонить маме", "Milk\nCall mom", "Молоко\nПодзвонити мамі");
        put("Каждое дело с новой строки. На виджете видно первые четыре, нажми на дело, чтобы отметить его.",
                "One task per line. The widget shows the first four, tap a task to mark it done.",
                "Кожна справа з нового рядка. На віджеті видно перші чотири, натисни на справу, щоб позначити її.");
        put("до отпуска", "until vacation", "до відпустки");
        put("до Нового года", "until New Year", "до Нового року");
        put("Нажми на город, чтобы заменить его.", "Tap a city to replace it.", "Натисни на місто, щоб замінити його.");
        put("Город для погоды", "City for the weather", "Місто для погоди");
        put("Название города", "City name", "Назва міста");
        put("Найти", "Find", "Знайти");
        put("Геолокация не нужна: отправляются только координаты выбранного города. Погода обновляется раз в час, по нажатию на виджет — сразу.",
                "No location access needed: only the coordinates of the chosen city are sent. The weather updates every hour, or right away when you tap the widget.",
                "Геолокація не потрібна: надсилаються лише координати обраного міста. Погода оновлюється щогодини, а після натискання на віджет — одразу.");
        put("Ищу…", "Searching…", "Шукаю…");
        put("Нет связи. Проверь интернет и попробуй ещё раз.", "No connection. Check the internet and try again.", "Немає зв’язку. Перевір інтернет і спробуй ще раз.");
        put("Ничего не нашлось. Проверь название.", "Nothing found. Check the name.", "Нічого не знайшлося. Перевір назву.");
        put("Заменить фото", "Replace photo", "Замінити фото");
        put("Выбрать фото", "Choose photo", "Вибрати фото");
        put("На телефоне нет приложения для выбора фото", "No app on the phone can pick a photo", "На телефоні немає застосунку для вибору фото");
        put("Фигура", "Shape", "Фігура");
        put("Печенька", "Cookie", "Печиво");
        put("Капля", "Drop", "Крапля");
        put("Круг", "Circle", "Коло");
        put("Карточка", "Card", "Картка");
        put("Не получилось открыть это фото", "Couldn't open this photo", "Не вдалося відкрити це фото");
        put("Доступ есть", "Access granted", "Доступ є");
        put("Нужен доступ к уведомлениям", "Notification access needed", "Потрібен доступ до сповіщень");
        put("Включи музыку, и она появится на виджете.", "Play some music and it will show up on the widget.", "Увімкни музику, і вона з’явиться на віджеті.");
        put("Android показывает играющую песню только приложениям с этим доступом. Сами уведомления WidgetsYou не читает и никуда не отправляет.\n\nЕсли переключатель серый: Настройки → Приложения → WidgetsYou → три точки → «Разрешить ограниченные настройки».",
                "Android shows the playing song only to apps with this access. WidgetsYou doesn't read the notifications themselves or send them anywhere.\n\nIf the switch is grey: Settings → Apps → WidgetsYou → three dots → “Allow restricted settings”.",
                "Android показує пісню, що грає, лише застосункам із цим доступом. Самі сповіщення WidgetsYou не читає й нікуди не надсилає.\n\nЯкщо перемикач сірий: Налаштування → Застосунки → WidgetsYou → три крапки → «Дозволити обмежені налаштування».");
        put("Открыть настройки доступа", "Open access settings", "Відкрити налаштування доступу");
        put("Прошивка не даёт открыть эти настройки", "The firmware doesn't let us open these settings", "Прошивка не дає відкрити ці налаштування");
        put("Название", "Name", "Назва");
        put("Стаканы воды", "Glasses of water", "Склянки води");
        put("Цель на день", "Daily goal", "Ціль на день");
        put("Без цели", "No goal", "Без цілі");
        put("Каждый день с нуля", "Start from zero every day", "Щодня з нуля");
        put("Да", "Yes", "Так");
        put("Нет", "No", "Ні");
        put("Нажми на виджет, чтобы прибавить один. На карандаш, чтобы изменить или сбросить.",
                "Tap the widget to add one. Tap the pencil to edit or reset.",
                "Натисни на віджет, щоб додати один. На олівець, щоб змінити або скинути.");
        put("Сбросить до нуля", "Reset to zero", "Скинути до нуля");
        put("Восход и закат считаются для города из погоды.", "Sunrise and sunset are for the weather city.", "Схід і захід рахуються для міста з погоди.");

        // widgets
        put("Сегодня", "Today", "Сьогодні");
        put("Прошло", "Passed", "Минуло");
        put("прошло ", "elapsed ", "минуло ");
        put("Выбери город", "Choose a city", "Обери місто");
        put("Ясно", "Clear", "Ясно");
        put("Облачно", "Partly cloudy", "Хмарно");
        put("Пасмурно", "Overcast", "Похмуро");
        put("Туман", "Fog", "Туман");
        put("Гроза", "Thunderstorm", "Гроза");
        put("Снег", "Snow", "Сніг");
        put("Морось", "Drizzle", "Мряка");
        put("Ливень", "Showers", "Злива");
        put("Дождь", "Rain", "Дощ");
        put("Нажми, чтобы записать", "Tap to write", "Натисни, щоб записати");
        put("Дела", "Tasks", "Справи");
        put(" из ", " of ", " з ");
        put("Нажми, чтобы добавить", "Tap to add", "Натисни, щоб додати");
        put("Выбери фото", "Choose a photo", "Обери фото");
        put("Ничего не играет", "Nothing is playing", "Нічого не грає");
        put("Включи музыку", "Play some music", "Увімкни музику");
        put("Нажми, чтобы дать доступ", "Tap to give access", "Натисни, щоб надати доступ");
        put("Без названия", "Untitled", "Без назви");
        put("Купить мандарины и гирлянду", "Buy tangerines and a garland", "Купити мандарини й гірлянду");
        put("Поменять обои", "Change the wallpaper", "Змінити шпалери");
        put("Поставить виджеты", "Add widgets", "Поставити віджети");
        put("Выбрать цвет", "Pick a color", "Обрати колір");
        put("Похвастаться", "Show off", "Похизуватися");
        put("Название песни", "Song title", "Назва пісні");
        put("Исполнитель", "Artist", "Виконавець");
        put("Твой город", "Your city", "Твоє місто");
        put("Заряжен", "Charged", "Заряджено");
        put("Заряжается", "Charging", "Заряджається");
        put("до 100% ", "to 100% in ", "до 100% за ");
        put("ещё около ", "about ", "ще близько ");
        put(" мин", " min", " хв");
        put(" ч", " h", " год");
        put(" ГБ", " GB", " ГБ");
        put("%.1f из %.1f ГБ", "%.1f of %.1f GB", "%.1f з %.1f ГБ");
        put("Нажми сюда", "Tap here", "Натисни сюди");
        put("Загружаю погоду…", "Loading the weather…", "Завантажую погоду…");
        put("Нет связи, нажми ещё раз", "No connection, tap again", "Немає зв’язку, натисни ще раз");
        put("Прогноз устарел, нажми", "Forecast is old, tap", "Прогноз застарів, натисни");
        put("Не удалось загрузить", "Couldn't load", "Не вдалося завантажити");
        put("Восход", "Sunrise", "Схід");
        put("Закат", "Sunset", "Захід");
        put("Длина дня", "Day length", "Тривалість дня");
        put("Цель: ", "Goal: ", "Ціль: ");
        put("Цель выполнена", "Goal reached", "Ціль виконано");
    }
}
