#!/usr/bin/env sh
set -eu

project_dir=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
apk_path=${1:-"$project_dir/app/build/outputs/apk/debug/app-debug.apk"}

if [ ! -f "$apk_path" ]; then
    echo "APK não encontrado: $apk_path" >&2
    echo "Execute ./gradlew :app:assembleDebug antes desta verificação." >&2
    exit 1
fi

if [ -n "${AAPT:-}" ] && [ -x "$AAPT" ]; then
    aapt_path=$AAPT
elif [ -n "${ANDROID_HOME:-}" ]; then
    aapt_path=$(find "$ANDROID_HOME/build-tools" -type f -name aapt 2>/dev/null | sort -V | tail -n 1)
else
    aapt_path=
fi

if [ -z "$aapt_path" ] || [ ! -x "$aapt_path" ]; then
    echo "aapt não encontrado. Defina ANDROID_HOME ou AAPT." >&2
    exit 1
fi

permissions=$($aapt_path dump permissions "$apk_path")
printf '%s\n' "$permissions"

if printf '%s\n' "$permissions" | grep -q 'android.permission.INTERNET'; then
    echo "Falha: o APK declara android.permission.INTERNET." >&2
    exit 1
fi

echo "OK: o APK não declara permissão de internet."
