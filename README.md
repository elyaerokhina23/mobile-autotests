# Автотесты мобильного приложения (Android)

Платформа: **Android**. Инструменты: **Espresso** (UI-тесты), **UiAutomator** (системные действия и прерывания),
**JUnit4**, **GitHub Actions** + `reactivecircus/android-emulator-runner` (прогон на эмуляторе в CI).

Тестируемое приложение — **TaskFlow** (модуль `app`): экран входа и список задач
(добавление, отметка выполнения, удаление, валидация, счётчик выполненных).

## Как запустить

Локально (запущенный эмулятор или подключённое устройство):

```bash
./gradlew connectedDebugAndroidTest
# или со сбором логов и артефактов в ./artifacts
./scripts/run-ui-tests.sh
```

Отдельный класс:

```bash
./gradlew connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=ru.taskflow.app.tests.InterruptionsTest
```

В CI тесты запускаются автоматически на каждый push / pull request (`.github/workflows/android-ui-tests.yml`):
эмулятор API 29 x86_64 с KVM, отключённые анимации, кэш AVD.

## Структура тестов

```
app/src/androidTest/java/ru/taskflow/app/
├── core/            инфраструктура: Device, TestLogger (шаги + лог), Artifacts, Screenshots, Wait, TestContext
├── matchers/        собственные Hamcrest-матчеры
│   ├── RecyclerViewMatchers     hasItemCount, atPosition, hasItem, hasNoItem
│   ├── TextInputLayoutMatchers  hasErrorText (строка / матчер / @StringRes), hasNoError
│   ├── TextViewMatchers         hasStrikeThroughText, hasRegularText
│   └── TaskMatchers             доменные: taskWithTitle, completedTask, activeTask
├── actions/         собственный ViewAction: clickChildWithId (клик по View внутри элемента списка)
├── screens/         Page Object
│   ├── elements/    UiElement, ListElement — обёртки над ViewInteraction
│   ├── BaseScreen   verifyOpened, screenshot, шаги с логированием, fluent-цепочки (self-type)
│   ├── LoginScreen
│   ├── TasksScreen
│   └── AddTaskDialog
├── interruptions/   Interruptions (поворот, фон, пересоздание, блокировка экрана, шторка),
│                    SystemDialogs (локскрин, ANR-диалог, системные панели)
├── rules/           TestContextRule, DeviceReadyRule, ScreenshotOnFailureRule, ArtifactsFailureHandler
├── data/            TestData — тестовые пользователи и задачи
└── tests/           BaseUiTest, LoginTest, LoginValidationTest (Parameterized), TasksTest, InterruptionsTest
```

Тесты не обращаются к `onView` напрямую — только к методам экранов. Экраны не знают про Espresso —
только про свои элементы (`UiElement`/`ListElement`). Сами Espresso-вызовы собраны в одном месте.

```kotlin
tasksScreen
    .verifyOpened()
    .addTasks(BUY_MILK, WRITE_REPORT)
    .toggleTask(WRITE_REPORT)
    .assertCompleted(WRITE_REPORT)
    .assertCounter(done = 1, total = 2)
    .screenshot("completed")
```

## Скриншоты, логи, прерывания

**Скриншоты**
- по ходу теста: `screen.screenshot("name")`;
- при падении Espresso-проверки — `ArtifactsFailureHandler` (через `Espresso.setFailureHandler`) снимает экран
  и XML-дамп иерархии **до** закрытия активити;
- при любом другом падении — `ScreenshotOnFailureRule`.

Файлы пишутся через `TestStorage` и после прогона лежат в
`app/build/outputs/connected_android_test_additional_output/…/<Класс>/<метод>/`.

**Логи**
- каждый шаг и действие пишутся в Logcat с тегом `UITest` (вложенные шаги: ▶ / ✔ / ✘);
- для каждого теста сохраняется отдельный `test.log`;
- в CI дополнительно сохраняются полный `logcat-full.txt` и отфильтрованный `logcat-tests.txt`.

**Прерывания** (`InterruptionsTest`)
| Прерывание | Как эмулируется |
|---|---|
| поворот экрана | `UiDevice.setOrientationLeft/Natural` + ожидание новой конфигурации |
| уход в фон и возврат | `ActivityScenario.moveToState(CREATED → RESUMED)` |
| пересоздание активити | `ActivityScenario.recreate()` |
| блокировка экрана | `UiDevice.sleep/wakeUp` + снятие локскрина |
| шторка уведомлений | `UiDevice.openNotification` + закрытие |
| системный ANR-диалог | `SystemDialogs.closeAnrDialogIfShown` перед тестом и после каждого прерывания |

После каждого прерывания тест дожидается, что приложение снова на переднем плане, и проверяет,
что состояние (список, отметки, счётчик, введённый текст в диалоге и на форме входа) не потерялось.

## Артефакты CI

В каждом запуске workflow прикрепляется архив `ui-test-artifacts-api-29`:

```
artifacts/
├── logcat-full.txt
├── logcat-tests.txt
├── test-artifacts/   скриншоты, test.log, дампы иерархии по тестам
├── html-report/      HTML-отчёт Gradle
└── junit-xml/        JUnit XML (публикуется как check в PR)
```

## Тестовые данные

Учётная запись для входа: `student@taskflow.ru` / `qwerty123`.
