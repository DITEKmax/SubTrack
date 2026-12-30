<p align="right">
  <strong>Русский</strong> | <a href="./README.en.md">English</a>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="design/assets/logo/M08-tarsier-dark.svg">
    <img src="design/assets/logo/M08-tarsier-light.svg" width="120" alt="Логотип SubTrack">
  </picture>
</p>

<h1 align="center">SubTrack</h1>

<hr>

<p align="center">
  Kotlin · Jetpack Compose · Material 3 · Navigation 3<br>
  Ktor · Room · Coroutines · DataStore · JUnit · Gradle
</p>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/screens/cover-dark.png">
  <img src="docs/images/screens/cover-light.png" alt="Вход, подписки и настройки SubTrack" width="1200">
</picture>

## О приложении

SubTrack — учебное Android-приложение для просмотра подписок: стоимости, периодичности и даты следующего платежа. Приложение загружает подписки порциями, сохраняет их для офлайн-просмотра, экспортирует JSON-снимок в «Загрузки» и восстанавливает удалённый файл из внутренней копии. В настройках доступны светлая, тёмная и системная темы, три акцента, масштаб текста и русский или английский язык.

Регистрация и вход работают с учебной учётной записью в памяти процесса. Подписки и настройки сохраняются локально.

## Экраны и состояния

<details>
<summary>Все экраны и состояния</summary>

### Светлая тема

<table>
  <tr>
    <td align="center"><img src="docs/images/screens/login-light.png" width="240" alt="Вход"><br>Вход</td>
    <td align="center"><img src="docs/images/screens/registration-light.png" width="240" alt="Регистрация"><br>Регистрация</td>
    <td align="center"><img src="docs/images/screens/known-user-light.png" width="240" alt="Возврат после регистрации"><br>Возврат после регистрации</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/images/screens/subscriptions-light.png" width="240" alt="Подписки"><br>Подписки</td>
    <td align="center"><img src="docs/images/screens/settings-light.png" width="240" alt="Настройки"><br>Настройки</td>
    <td align="center"><img src="docs/images/screens/empty-subscriptions-light.png" width="240" alt="Пустой список"><br>Пустой список</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/images/screens/loading-light.png" width="240" alt="Загрузка"><br>Загрузка</td>
    <td align="center"><img src="docs/images/screens/load-error-light.png" width="240" alt="Ошибка загрузки"><br>Ошибка загрузки</td>
    <td align="center"><img src="docs/images/screens/sign-in-error-light.png" width="240" alt="Ошибка входа"><br>Ошибка входа</td>
  </tr>
</table>

### Тёмная тема

<table>
  <tr>
    <td align="center"><img src="docs/images/screens/login-dark.png" width="240" alt="Вход"><br>Вход</td>
    <td align="center"><img src="docs/images/screens/registration-dark.png" width="240" alt="Регистрация"><br>Регистрация</td>
    <td align="center"><img src="docs/images/screens/known-user-dark.png" width="240" alt="Возврат после регистрации"><br>Возврат после регистрации</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/images/screens/subscriptions-dark.png" width="240" alt="Подписки"><br>Подписки</td>
    <td align="center"><img src="docs/images/screens/settings-dark.png" width="240" alt="Настройки"><br>Настройки</td>
    <td align="center"><img src="docs/images/screens/empty-subscriptions-dark.png" width="240" alt="Пустой список"><br>Пустой список</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/images/screens/loading-dark.png" width="240" alt="Загрузка"><br>Загрузка</td>
    <td align="center"><img src="docs/images/screens/load-error-dark.png" width="240" alt="Ошибка загрузки"><br>Ошибка загрузки</td>
    <td align="center"><img src="docs/images/screens/sign-in-error-dark.png" width="240" alt="Ошибка входа"><br>Ошибка входа</td>
  </tr>
</table>

</details>

## Клонирование и запуск

```bash
git clone --branch lab-6 https://github.com/DITEKmax/SubTrack.git
cd SubTrack
```

Откройте проект в Android Studio, выполните Gradle Sync и запустите конфигурацию `app`.

Текущая конфигурация проекта: `minSdk = 36`, `compileSdk = 37`.

## Лабораторные работы

Каждая работа сохранена в отдельной ветке и продолжает предыдущую.

| № | Тема | Ветка |
|---|---|---|
| 1 | Activity, жизненный цикл и передача данных | [lab-1](https://github.com/DITEKmax/SubTrack/tree/lab-1) |
| 2 | Single Activity и навигация между Compose-экранами | [lab-2](https://github.com/DITEKmax/SubTrack/tree/lab-2) |
| 3 | Сетевые запросы и постраничная загрузка | [lab-3](https://github.com/DITEKmax/SubTrack/tree/lab-3) |
| 4 | Настройки, файлы и резервное копирование | [lab-4](https://github.com/DITEKmax/SubTrack/tree/lab-4) |
| 5 | Локальная база данных Room | [lab-5](https://github.com/DITEKmax/SubTrack/tree/lab-5) |
| 6 | Модульное и инструментальное тестирование | [lab-6](https://github.com/DITEKmax/SubTrack/tree/lab-6) |

Актуальная реализация находится в `lab-6`. В `main` сохранена исходная подготовка проекта.

## Реализация по работам

### 1. Activity, жизненный цикл и передача данных

Четыре Activity: вход, регистрация, подписки и настройки. Данные передаются через `Intent` extras; результат регистрации возвращается через Activity Result API. События жизненного цикла записываются в Logcat.

Код: [StartActivity.kt](https://github.com/DITEKmax/SubTrack/blob/lab-1/app/src/main/java/com/ditekmax/subtrack/StartActivity.kt) · [RegistrationActivity.kt](https://github.com/DITEKmax/SubTrack/blob/lab-1/app/src/main/java/com/ditekmax/subtrack/RegistrationActivity.kt) · [ContentActivity.kt](https://github.com/DITEKmax/SubTrack/blob/lab-1/app/src/main/java/com/ditekmax/subtrack/ContentActivity.kt) · [SettingsActivity.kt](https://github.com/DITEKmax/SubTrack/blob/lab-1/app/src/main/java/com/ditekmax/subtrack/SettingsActivity.kt) · [LoggedActivity.kt](https://github.com/DITEKmax/SubTrack/blob/lab-1/app/src/main/java/com/ditekmax/subtrack/LoggedActivity.kt).

### 2. Single Activity и навигация между Compose-экранами

Приложение переведено на одну `MainActivity` и четыре composable-экрана. Навигация построена на `rememberNavBackStack`, `NavDisplay` и `entryProvider`. Типизированные маршруты содержат аргументы профиля.

После регистрации обновляется маршрут входа и удаляется экран регистрации из back stack. После успешного входа история авторизации очищается. Жизненный цикл экранов логируется отдельно.

Код: [MainActivity.kt](https://github.com/DITEKmax/SubTrack/blob/lab-2/app/src/main/java/com/ditekmax/subtrack/MainActivity.kt) · [AppRoutes.kt](https://github.com/DITEKmax/SubTrack/blob/lab-2/app/src/main/java/com/ditekmax/subtrack/AppRoutes.kt) · [ScreenLifecycleLogger.kt](https://github.com/DITEKmax/SubTrack/blob/lab-2/app/src/main/java/com/ditekmax/subtrack/ScreenLifecycleLogger.kt).

### 3. Сетевые запросы и постраничная загрузка

Ktor Client выполняет HTTP-запросы и десериализует JSON через Kotlin Serialization. Подписки загружаются порциями по пять записей. Следующая порция определяется значением `nextOffset`; `null` означает конец списка.

В интерфейсе предусмотрены загрузка, ошибка, повтор запроса, обновление и кнопка догрузки.

Код: [SubscriptionService.kt](https://github.com/DITEKmax/SubTrack/blob/lab-3/app/src/main/java/com/ditekmax/subtrack/network/SubscriptionService.kt) · [Subscription.kt](https://github.com/DITEKmax/SubTrack/blob/lab-3/app/src/main/java/com/ditekmax/subtrack/model/Subscription.kt) · [ContentFragment.kt](https://github.com/DITEKmax/SubTrack/blob/lab-3/app/src/main/java/com/ditekmax/subtrack/ContentFragment.kt).

#### Учебный API

На Cloudflare Workers развёрнут HTTP API с демонстрационными подписками:

```http
GET https://subtrack-api.wolterfoundation.workers.dev/subscriptions?limit=5&offset=0
```

Ответ содержит массив `items` и указатель следующей порции `nextOffset`. Запись подписки включает `id`, `name`, `price`, `period`, `paymentDate` и `icon`.

### 4. Настройки, файлы и резервное копирование

Тема и акцент сохраняются в SharedPreferences, язык и масштаб текста — в Preferences DataStore.

После завершения загрузки всех порций создаётся JSON-снимок `Download/subtrack_4.txt` через MediaStore. В настройках отображаются имя, расположение, размер и дата добавления файла. Перед удалением содержимое копируется в `filesDir`; восстановление создаёт файл в «Загрузках» заново.

Добавлен офлайн-просмотр из экспортного файла или внутренней копии.

Код: [AppearancePreferences.kt](https://github.com/DITEKmax/SubTrack/blob/lab-4/app/src/main/java/com/ditekmax/subtrack/AppearancePreferences.kt) · [AppearanceDataStore.kt](https://github.com/DITEKmax/SubTrack/blob/lab-4/app/src/main/java/com/ditekmax/subtrack/AppearanceDataStore.kt) · [SubscriptionExport.kt](https://github.com/DITEKmax/SubTrack/blob/lab-4/app/src/main/java/com/ditekmax/subtrack/storage/SubscriptionExport.kt) · [SubscriptionFileDetails.kt](https://github.com/DITEKmax/SubTrack/blob/lab-4/app/src/main/java/com/ditekmax/subtrack/SubscriptionFileDetails.kt).

### 5. Локальная база данных Room

Подписки хранятся в таблице `subscriptions` базы `subtrack.db`. DAO содержит чтение, вставку или обновление, изменение и удаление записей.

Интерфейс наблюдает за таблицей через `Flow` и `collectAsStateWithLifecycle`. При наличии локальных данных список открывается без сетевого запроса. Обновление запрашивается пользователем: первая страница заменяет таблицу в транзакции, следующие добавляются через `@Upsert`.

Изменения базы можно проверить через Database Inspector — список реагирует на них без перезапуска приложения.

Код: [Subscription.kt](https://github.com/DITEKmax/SubTrack/blob/lab-5/app/src/main/java/com/ditekmax/subtrack/model/Subscription.kt) · [SubscriptionDao.kt](https://github.com/DITEKmax/SubTrack/blob/lab-5/app/src/main/java/com/ditekmax/subtrack/storage/SubscriptionDao.kt) · [SubscriptionDatabase.kt](https://github.com/DITEKmax/SubTrack/blob/lab-5/app/src/main/java/com/ditekmax/subtrack/storage/SubscriptionDatabase.kt) · [SubscriptionRepository.kt](https://github.com/DITEKmax/SubTrack/blob/lab-5/app/src/main/java/com/ditekmax/subtrack/storage/SubscriptionRepository.kt) · [ContentFragment.kt](https://github.com/DITEKmax/SubTrack/blob/lab-5/app/src/main/java/com/ditekmax/subtrack/ContentFragment.kt).

### 6. Модульное и инструментальное тестирование

Четыре тестовых класса: **6 модульных тестов и 10 инструментальных**.

Модульные тесты проверяют сопоставление учётных данных и поведение модели подписки. UI-тесты проверяют валидацию регистрации, возврат данных, вход, состояния списка, повтор загрузки и сохранение выбранных настроек при возврате между экранами.

Навигационный граф выделен в `AppNavigation`. Для проверки состояний списка используются фикстуры: внешний API и файловые операции в этих UI-сценариях не вызываются.

Код: [AuthenticationTest.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/test/java/com/ditekmax/subtrack/AuthenticationTest.kt) · [SubscriptionTest.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/test/java/com/ditekmax/subtrack/SubscriptionTest.kt) · [RegistrationFragmentTest.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/androidTest/java/com/ditekmax/subtrack/RegistrationFragmentTest.kt) · [AppNavigationTest.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/androidTest/java/com/ditekmax/subtrack/AppNavigationTest.kt) · [AppNavigation.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/main/java/com/ditekmax/subtrack/AppNavigation.kt).

## Эмулятор

Приложение проверяется на AVD **Samsung Galaxy S24 Ultra**: Android 16 (API 36.1), Google APIs `x86_64`, экран 1440 × 3120 и плотность 480 dpi.

Скин доступен в [официальном каталоге Samsung](https://developer.samsung.com/galaxy-emulator-skin/galaxy-s.html).

<details>
<summary>Настройка эмулятора по шагам</summary>

### 1. Установите компоненты SDK

Откройте **Tools → SDK Manager → SDK Tools**. Убедитесь, что установлены **Android Emulator** и **Android SDK Platform-Tools**. При установке компонентов нажмите **Apply**.

Для сборки текущего проекта также нужна **Android SDK Platform 37** на вкладке **SDK Platforms**.

![SDK Tools: вкладка, Android Emulator и Platform-Tools](docs/images/emulator/sdk-tools.png)

На снимке: **1** — SDK Tools; **2** — Android Emulator; **3** — Android SDK Platform-Tools.

### 2. Скачайте скин Samsung

В каталоге Samsung найдите **Galaxy S24 Ultra → Download Skin** и распакуйте ZIP в постоянную папку. Для подключения понадобится вложенная папка, содержащая файл `layout`.

### 3. Создайте аппаратный профиль

Откройте **Tools → Device Manager → + → Create Virtual Device → New hardware profile…** и замените исходные значения полей:

| Номер на снимке | Поле | Значение |
|---|---|---|
| 1 | Device Name | Samsung Galaxy S24 Ultra |
| 2 | Screen size | 6.8 inch |
| 3 | Resolution | 1440 × 3120 px |

![Поля аппаратного профиля](docs/images/emulator/hardware-profile.png)

### 4. Подключите скин

Прокрутите параметры профиля до **Default Skin**. Нажмите значок папки (**1**) и выберите распакованную папку с файлом `layout`, затем **Finish** (**2**).

![Default Skin: выбор папки и завершение профиля](docs/images/emulator/default-skin.png)

### 5. Выберите системный образ

В списке устройств выберите созданный профиль и нажмите **Next**. На странице **Configure virtual device** задайте:

- **1 — API:** Android 16, API 36.1;
- **2 — Services:** Google APIs;
- **3 — System Image:** Google APIs Intel x86_64 Atom System Image;
- **4 — Finish:** завершение создания AVD. Если образ ещё не установлен, мастер предложит его загрузить.

![Выбор Android 16 и Google APIs x86_64](docs/images/emulator/system-image.png)

### 6. Запустите устройство

В **Device Manager** нажмите **▶** у созданного AVD. После загрузки Android выберите это устройство на панели Android Studio, переключите конфигурацию запуска на **app** и нажмите **Run**.

Чтобы отображалась рамка Samsung, откройте **Settings → Tools → Emulator**, отключите **Launch in the Running Devices tool window** и перезапустите AVD. Подключение скина описано в [официальной инструкции Samsung](https://developer.samsung.com/galaxy-emulator-skin/guide.html).

</details>

## Дизайн

Интерфейс использует светлую и тёмную палитры, три радиальных градиента на фоне, карточки с тонким контуром, градиентным бликом и мягкой тенью.

### Цветовые токены

Базовые значения при стандартном акценте:

| Токен | Светлая тема | Тёмная тема |
|---|---|---|
| Фон | `#F0F2F7` | `#121C2A` |
| Поверхность | `#FBFCFE` | `#26354A` |
| Поле ввода | `#FFFFFF` | `#1C293A` |
| Основной текст | `#1B2C3C` | `#E8F1F7` |
| Вторичный текст | `#4C5C70` | `#B6C7D6` |
| Основной акцент | `#0C6D72` | `#83DDD2` |
| Вторичный акцент | `#70499C` | `#C1A6EB` |
| Ошибка | `#B3324F` | `#FFA3B6` |

### Типографика

Гарнитура — **Geologica Variable**. В приложении настроены веса `400`, `750` и `800`.

| Стиль | Размер / интерлиньяж | Вес |
|---|---|---|
| `headlineMedium` | 28 / 36 sp | 800 |
| `titleSmall` | 14 / 20 sp | 750 |
| `bodyLarge` | 16 / 24 sp | 400 |
| `bodyMedium` | 14 / 20 sp | 400 |
| `bodySmall` | 12 / 16 sp | 400 |
| Название и стоимость подписки | 13 / 16,9 sp | 750 |

Пользовательский масштаб текста: `100%`, `115%`, `130%`.

### Размеры компонентов

| Элемент | Параметры |
|---|---|
| Горизонтальные отступы экранов | 21–22 dp |
| Карточка подписки | Радиус 19 dp, внутренний отступ 12 dp, минимальная высота 77 dp |
| Интервал между карточками | 9 dp |
| Поля авторизации | Радиус 26 dp, минимальная высота 52 dp |
| Основная кнопка авторизации | Радиус 26 dp, минимальная высота 52 dp |

Исходники: [Color.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/main/java/com/ditekmax/subtrack/ui/theme/Color.kt) · [Type.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/main/java/com/ditekmax/subtrack/ui/theme/Type.kt) · [Theme.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/main/java/com/ditekmax/subtrack/ui/theme/Theme.kt) · [Background.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/main/java/com/ditekmax/subtrack/ui/theme/Background.kt).

## Запуск тестов

Команды для PowerShell из корня проекта. Для инструментальных тестов нужен запущенный эмулятор или подключённое устройство.

Отдельный сценарий выбора настроек и возврата между экранами:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=com.ditekmax.subtrack.AppNavigationTest#appearanceSelectionsRemainAfterBackNavigation"
```

Полный прогон модульных и инструментальных тестов:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

Открытие HTML-отчётов после полного прогона:

```powershell
Invoke-Item ".\app\build\reports\tests\testDebugUnitTest\index.html"
Invoke-Item ".\app\build\reports\androidTests\connected\debug\index.html"
```
