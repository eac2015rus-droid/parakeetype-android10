# Parakeetype для Android 10 — неофициальный форк

Этот репозиторий — **неофициальный форк** [Parakeetype](https://github.com/theScrabi/Parakeetype),
клавиатуры с офлайн-распознаванием речи на Parakeet Ultra. Оригинал требует Android 12
(API 31) и на Android 10–11 просто **не устанавливается** — менеджер пакетов отвечает
`INSTALL_FAILED_OLDER_SDK`.

Форк снижает минимальную версию до **Android 10 (API 29)**. Всё остальное прежнее:
то же офлайн-распознавание на устройстве, та же модель, никакого интернета.

**Изменения касаются только совместимости с API 29 — функциональность не урезана.**

## Зачем

Parakeet Ultra — это ~0.6 млрд параметров в INT8, распознавание целиком на телефоне без
сети. Это заметно точнее, чем Vosk-клавиатуры, и ощутимо компактнее, чем Whisper. Форк
существует, чтобы этим можно было пользоваться на телефонах, которые не получат Android 12.

## Что именно изменено

| Файл | Изменение |
|---|---|
| `app/build.gradle.kts` | `minSdk 31 → 29`, `versionCode/versionName`, только `arm64-v8a` |
| `audio/AudioCaptureManager.kt` | `AudioRecord.Builder.setContext()` (API 31) — под проверку версии; на API 29 рекордер создаётся без attribution-контекста |
| `recognition/ParakeetypeRecognitionService.kt` | `ContextParams` / `setNextAttributionSource` (API 31) — под проверку; на старых платформах запись идёт от контекста сервиса |
| `ime/ParakeetypeInputMethodService.kt` | `WindowManager.currentWindowMetrics` (API 30, 3 места) — под проверку; запасной путь через `displayMetrics` и `rootWindowInsets` |
| `crash/CrashReporter.kt` | `getHistoricalProcessExitReasons()` (API 30) — под проверку. Без неё вылетал бы `NoSuchMethodError`: это `Error`, а не `Exception`, и `catch (Exception)` его не поймал бы |
| `ui/theme/Theme.kt` | динамические цвета Material You (API 31) — под проверку; ниже API 31 статическая палитра |
| `res/values/colors.xml`, `res/values-night/colors.xml` | `@android:color/system_neutral1_*` (API 31) заменены на эквивалентные hex-значения |

`./gradlew lint` с `minSdk = 29` не находит ни одного `NewApi` — именно эта проверка ловит
такие ошибки.

Подробнее — в [PORTING-ANDROID-10.md](PORTING-ANDROID-10.md).

## Что на Android 10 не работает

- **Выбор языка распознавания** (API 33+). Модель многоязычная и определяет язык сама,
  так что это косметика.
- **Сегментированные сессии, тайминги слов и колбэки определения языка** в
  `SpeechRecognizer` (API 33/34). Сама клавиатура это не затрагивает.
- **Динамические цвета** — вместо них статическая палитра.

## Установка

1. Скачайте APK из [Releases](../../releases).
2. Установите, разрешив установку из неизвестных источников.
3. Откройте **Parakeetype** и включите клавиатуру в настройках:
   *Настройки → Система → Язык и ввод → Управление клавиатурами → Parakeetype*
   (на EMUI: *Настройки → Система и обновление → Язык и ввод*).
4. Выдайте разрешение на микрофон.
5. Нажмите **Import model file** и выберите скачанный `parakeetype_models.zip`.
6. Переключитесь на клавиатуру в любом приложении и нажмите микрофон.

### Модель

Архив модели (~630 МБ) **не лежит в этом репозитории** — GitHub не принимает файлы
больше 100 МБ. Он побайтово совпадает с ассетом апстрима, поэтому качайте оттуда:
[releases/tag/v0.6.0](https://github.com/theScrabi/Parakeetype/releases/tag/v0.6.0) →
`parakeetype_models.zip`.

При импорте приложение сверяет SHA-256 каждого файла с `ModelRegistry`.

## Подпись

APK подписан **самоподписанным ключом этого форка**, а не ключом апстрима. Для Android это
другое приложение: официальная версия не обновится поверх этой и наоборот. Перед установкой
одной нужно удалить другую.

## Сборка

Нужны JDK 17+ и Android SDK platform 37 / build-tools 36.

```bash
./gradlew assembleRelease
```

## Лицензия

GPL-3.0, как и у оригинала — см. [LICENSE](LICENSE). Это изменённая версия; автор
оригинала — [theScrabi](https://github.com/theScrabi/Parakeetype). Описание оригинала
сохранено в [README.upstream.md](README.upstream.md).
