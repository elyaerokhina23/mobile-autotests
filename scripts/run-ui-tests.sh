#!/usr/bin/env bash
# Запуск инструментальных тестов на подключённом эмуляторе/устройстве
# со сбором логов и артефактов в папку artifacts/.
set -u

ARTIFACTS_DIR="${ARTIFACTS_DIR:-artifacts}"
APP_ID="ru.taskflow.app"

mkdir -p "$ARTIFACTS_DIR"

echo "== Устройство =="
adb devices
adb shell getprop ro.build.version.release | sed 's/^/Android /'

# Полный logcat пишется параллельно с прогоном
adb logcat -c || true
adb logcat -v threadtime > "$ARTIFACTS_DIR/logcat-full.txt" 2>&1 &
LOGCAT_PID=$!

echo "== Прогон тестов =="
./gradlew connectedDebugAndroidTest --stacktrace
STATUS=$?

kill "$LOGCAT_PID" 2>/dev/null || true

# Отдельно - только логи тестов (тег UITest) и раннера
adb logcat -d -v time UITest:V TestRunner:V AndroidRuntime:E '*:S' > "$ARTIFACTS_DIR/logcat-tests.txt" 2>&1 || true

# Скриншоты, test.log и дампы иерархии, выгруженные AGP из TestStorage
cp -r app/build/outputs/connected_android_test_additional_output "$ARTIFACTS_DIR/test-artifacts" 2>/dev/null || true
# Запасной путь, если TestStorage недоступен (файлы во внешней папке приложения)
adb pull "/sdcard/Android/data/$APP_ID/files/test-artifacts" "$ARTIFACTS_DIR/test-artifacts-fallback" >/dev/null 2>&1 || true
# Отчёты
cp -r app/build/reports/androidTests/connected "$ARTIFACTS_DIR/html-report" 2>/dev/null || true
cp -r app/build/outputs/androidTest-results/connected "$ARTIFACTS_DIR/junit-xml" 2>/dev/null || true

echo "== Артефакты =="
find "$ARTIFACTS_DIR" -maxdepth 3 | head -50

exit $STATUS
