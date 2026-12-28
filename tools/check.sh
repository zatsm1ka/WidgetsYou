#!/bin/bash
# Запуск на эмуляторе: приложение открывается, не падает, экраны видны в логе.
adb install -r "$1" || exit 1
P=com.zatsm1ka.widgetsyou
adb logcat -c
shot() { adb exec-out screencap -p > s.png; python3 -c "
from PIL import Image; import base64,io
i=Image.open('s.png').convert('RGB'); i.thumbnail((420,900)); b=io.BytesIO(); i.save(b,'JPEG',quality=72)
s=base64.b64encode(b.getvalue()).decode()
for n in range(0,len(s),3000): print('SHOT $1 '+s[n:n+3000])"; }
adb shell am start -W -n $P/.MainActivity; sleep 6; shot list1
S=$(adb shell wm size | grep -oE '[0-9]+x[0-9]+' | tail -1); W=${S%x*}; H=${S#*x}
for n in 2 3 4; do adb shell input swipe $((W/2)) $((H*7/10)) $((W/2)) $((H*2/10)) 600; sleep 2; shot list$n; done
adb shell input tap $((W*3/4)) $((H-120)); sleep 3; shot colors1
adb shell input swipe $((W/2)) $((H*7/10)) $((W/2)) $((H*2/10)) 600; sleep 2; shot colors2
adb logcat -d | grep -E "FATAL|AndroidRuntime|$P" | tail -40
if adb logcat -d | grep -q "FATAL EXCEPTION"; then echo "::error::Приложение упало"; exit 1; fi
adb shell pidof $P || { echo "::error::Приложение закрылось"; exit 1; }
