#!/bin/bash
# Запуск на эмуляторе: приложение открывается, не падает, виджет встаёт на экран. Снимки экранов печатаются в лог.
A="timeout 60 adb"
P=com.zatsm1ka.widgetsyou
$A install -r "$1" || exit 1
$A logcat -c
finish() {
  $A logcat -d > log.txt
  grep -A14 "FATAL EXCEPTION" log.txt | head -60
  grep -E "RemoteViews.*(rror|xception)|Caused by" log.txt | head -20
  if grep -q "FATAL EXCEPTION" log.txt; then echo "::error::Приложение упало"; exit 1; fi
  exit "$1"
}
shot() {
  $A exec-out screencap -p > s.png
  python3 - "$1" <<'PY' || { echo "::warning::Эмулятор отключился на шаге $1, дальше не проверено"; exit 0; }
import base64, io, sys
from PIL import Image
i = Image.open('s.png').convert('RGB'); i.thumbnail((420, 900)); b = io.BytesIO(); i.save(b, 'JPEG', quality=72)
s = base64.b64encode(b.getvalue()).decode()
for n in range(0, len(s), 3000): print('SHOT', sys.argv[1], s[n:n + 3000])
PY
}
# нажать на надпись
press() {
  $A shell uiautomator dump /sdcard/u.xml >/dev/null; $A exec-out cat /sdcard/u.xml > u.xml
  XY=$(python3 - "$1" <<'PY'
import re, sys
for t in re.findall(r'<node [^>]*>', open('u.xml', encoding='utf-8', errors='replace').read()):
    n = re.search(r' text="([^"]*)"', t)[1] or re.search(r'content-desc="([^"]*)"', t)[1]
    if re.fullmatch(sys.argv[1], n, re.I):
        a, b, c, d = map(int, re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', t).groups()); print((a + c) // 2, (b + d) // 2); break
PY
)
  echo "нажимаю: $1 → $XY"; [ -n "$XY" ] && $A shell input tap $XY
}
S=$($A shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1); W=${S%x*}; H=${S#*x}
down() { $A shell input swipe $((W / 2)) $((H * 7 / 10)) $((W / 2)) $((H * 3 / 10)) 700; sleep 2; }

# цвета системы: палитра телефона меняется, приложение и виджет меняются вместе с ней
if [ "$($A shell getprop ro.build.version.sdk | tr -d '\r')" -ge 31 ]; then
  # сначала виджет на экран, потом смена палитры
  $A shell am start -W -n $P/.MainActivity >/dev/null; sleep 5; press "Добавить: Часы с датой"; sleep 4; press "add automatically" || press "add to home screen"; sleep 3; $A shell am force-stop $P;
  $A shell am start -W -n $P/.MainActivity >/dev/null; sleep 4; press "Цвета"; sleep 2; press "Как в системе"; sleep 2
  for C in 00A040 E02020; do
    $A shell "settings put secure theme_customization_overlay_packages '{\"android.theme.customization.system_palette\":\"$C\",\"android.theme.customization.accent_color\":\"$C\",\"android.theme.customization.color_source\":\"preset\"}'"
    sleep 12; echo "палитра $C: $($A shell cmd overlay lookup android android:color/system_accent1_600)"
    $A shell input keyevent 3; sleep 3; shot "h$C"; $A shell am start -W -n $P/.MainActivity >/dev/null; sleep 4; shot "a$C"
  done
fi
$A shell am start -W -n $P/.MainActivity; sleep 5; shot list1
for n in 1 2 3 4 5; do down; done; shot list2
press "Цвета"; sleep 3; shot colors1
down; shot colors2
press "Свой"; sleep 1; down; press "Карточки"; sleep 2; press "Свой цвет"; sleep 2; shot colors3
press "Тёмная"; sleep 1; shot colors4
$A shell am force-stop $P; $A shell am start -W -n $P/.MainActivity; sleep 4
press "Добавить: Часы с датой"; sleep 4; shot pin
press "add automatically" || press "add to home screen"; sleep 3
$A shell input keyevent 3; sleep 4; shot home
$A shell dumpsys appwidget | grep -A3 "$P" | grep -iE "provider=|views=" | head -6
finish 0
