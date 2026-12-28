"""Свой ключ подписи из секретов GitHub, тот же, что у Telegyou Lite. Без секретов APK только для проверки."""
import base64
import os
import pathlib
import re
import subprocess
import sys

store, password = os.environ.get("SIGN_KEYSTORE", ""), os.environ.get("SIGN_PASSWORD", "").strip()
if not store.strip() and not password:
    print("::warning::Секретов SIGN_KEYSTORE и SIGN_PASSWORD нет: APK подписан временным ключом, людям его раздавать нельзя")
    sys.exit(0)
if not store.strip() or not password:
    sys.exit("::error::Нужны оба секрета: SIGN_KEYSTORE и SIGN_PASSWORD")
if not re.fullmatch(r"[A-Za-z0-9_-]{12,}", password):
    sys.exit("::error::SIGN_PASSWORD: минимум 12 символов, только латиница, цифры, _ и -")
try:
    data = base64.b64decode("".join(store.split()), validate=True)
except ValueError:
    sys.exit("::error::SIGN_KEYSTORE: это не base64, скопируй значение заново")
path = pathlib.Path(os.environ["RUNNER_TEMP"]) / "own.keystore"
path.write_bytes(data)
check = subprocess.run(["keytool", "-list", "-keystore", str(path), "-storepass:env", "SIGN_PASSWORD", "-alias", "telegyoulite"],
                       env=dict(os.environ, SIGN_PASSWORD=password), capture_output=True, text=True)
if check.returncode:
    sys.exit("::error::Ключ не открылся: проверь пароль и имя ключа telegyoulite")
with open(os.environ["GITHUB_ENV"], "a") as env:
    env.write("SIGN_FILE=%s\n" % path)
print("Подпись: свой ключ")
