<p align="right">
  <a href="./README.md">Русский</a> | <strong>English</strong>
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="design/assets/logo/M08-tarsier-dark.svg">
    <img src="design/assets/logo/M08-tarsier-light.svg" width="120" alt="SubTrack logo">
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
  <img src="docs/images/screens/cover-light.png" alt="SubTrack sign-in, subscriptions, and settings" width="1200">
</picture>

## About

SubTrack is an educational Android application for viewing subscriptions, their cost, billing frequency, and next payment date. It loads subscriptions in batches, stores them for offline viewing, exports a JSON snapshot to Downloads, and restores a deleted file from a private backup. Settings include light, dark, and system themes, three accent options, text scaling, and Russian or English.

Registration and sign-in use a demonstration account held in process memory. Subscriptions and settings are stored locally.

## Screens and states

<details>
<summary>All screens and states</summary>

### Light theme

<table>
  <tr>
    <td align="center"><img src="docs/images/screens/login-light.png" width="240" alt="Sign in"><br>Sign in</td>
    <td align="center"><img src="docs/images/screens/registration-light.png" width="240" alt="Registration"><br>Registration</td>
    <td align="center"><img src="docs/images/screens/known-user-light.png" width="240" alt="Back from registration"><br>Back from registration</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/images/screens/subscriptions-light.png" width="240" alt="Subscriptions"><br>Subscriptions</td>
    <td align="center"><img src="docs/images/screens/settings-light.png" width="240" alt="Settings"><br>Settings</td>
    <td align="center"><img src="docs/images/screens/empty-subscriptions-light.png" width="240" alt="Empty list"><br>Empty list</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/images/screens/loading-light.png" width="240" alt="Loading"><br>Loading</td>
    <td align="center"><img src="docs/images/screens/load-error-light.png" width="240" alt="Loading error"><br>Loading error</td>
    <td align="center"><img src="docs/images/screens/sign-in-error-light.png" width="240" alt="Sign-in error"><br>Sign-in error</td>
  </tr>
</table>

### Dark theme

<table>
  <tr>
    <td align="center"><img src="docs/images/screens/login-dark.png" width="240" alt="Sign in"><br>Sign in</td>
    <td align="center"><img src="docs/images/screens/registration-dark.png" width="240" alt="Registration"><br>Registration</td>
    <td align="center"><img src="docs/images/screens/known-user-dark.png" width="240" alt="Back from registration"><br>Back from registration</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/images/screens/subscriptions-dark.png" width="240" alt="Subscriptions"><br>Subscriptions</td>
    <td align="center"><img src="docs/images/screens/settings-dark.png" width="240" alt="Settings"><br>Settings</td>
    <td align="center"><img src="docs/images/screens/empty-subscriptions-dark.png" width="240" alt="Empty list"><br>Empty list</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/images/screens/loading-dark.png" width="240" alt="Loading"><br>Loading</td>
    <td align="center"><img src="docs/images/screens/load-error-dark.png" width="240" alt="Loading error"><br>Loading error</td>
    <td align="center"><img src="docs/images/screens/sign-in-error-dark.png" width="240" alt="Sign-in error"><br>Sign-in error</td>
  </tr>
</table>

</details>

## Clone and run

```bash
git clone --branch lab-6 https://github.com/DITEKmax/SubTrack.git
cd SubTrack
```

Open the project in Android Studio, run Gradle Sync, and launch the `app` configuration.

Current SDK configuration: `minSdk = 36`, `compileSdk = 37`.

## Laboratory assignments

Each assignment has its own branch and builds on the previous one.

| No. | Topic | Branch |
|---|---|---|
| 1 | Activities, lifecycle, and data passing | [lab-1](https://github.com/DITEKmax/SubTrack/tree/lab-1) |
| 2 | Single Activity and Compose navigation | [lab-2](https://github.com/DITEKmax/SubTrack/tree/lab-2) |
| 3 | Network requests and pagination | [lab-3](https://github.com/DITEKmax/SubTrack/tree/lab-3) |
| 4 | Preferences, files, and backups | [lab-4](https://github.com/DITEKmax/SubTrack/tree/lab-4) |
| 5 | Local storage with Room | [lab-5](https://github.com/DITEKmax/SubTrack/tree/lab-5) |
| 6 | Unit and instrumented testing | [lab-6](https://github.com/DITEKmax/SubTrack/tree/lab-6) |

The current implementation is in `lab-6`. The `main` branch contains the initial project setup.

## Implementation by assignment

### 1. Activities, lifecycle, and data passing

Four activities handle sign-in, registration, subscriptions, and settings. Data is passed through `Intent` extras, and registration returns a result through the Activity Result API. Lifecycle events are logged to Logcat.

Code: [StartActivity.kt](https://github.com/DITEKmax/SubTrack/blob/lab-1/app/src/main/java/com/ditekmax/subtrack/StartActivity.kt) · [RegistrationActivity.kt](https://github.com/DITEKmax/SubTrack/blob/lab-1/app/src/main/java/com/ditekmax/subtrack/RegistrationActivity.kt) · [ContentActivity.kt](https://github.com/DITEKmax/SubTrack/blob/lab-1/app/src/main/java/com/ditekmax/subtrack/ContentActivity.kt) · [SettingsActivity.kt](https://github.com/DITEKmax/SubTrack/blob/lab-1/app/src/main/java/com/ditekmax/subtrack/SettingsActivity.kt) · [LoggedActivity.kt](https://github.com/DITEKmax/SubTrack/blob/lab-1/app/src/main/java/com/ditekmax/subtrack/LoggedActivity.kt).

### 2. Single Activity and Compose navigation

The application uses a single `MainActivity` and four composable screens. Navigation is built with `rememberNavBackStack`, `NavDisplay`, and `entryProvider`. Typed routes carry profile arguments.

Registration updates the sign-in route and removes the registration screen from the back stack. Successful sign-in clears the authentication history. Screen lifecycle events are logged separately.

Code: [MainActivity.kt](https://github.com/DITEKmax/SubTrack/blob/lab-2/app/src/main/java/com/ditekmax/subtrack/MainActivity.kt) · [AppRoutes.kt](https://github.com/DITEKmax/SubTrack/blob/lab-2/app/src/main/java/com/ditekmax/subtrack/AppRoutes.kt) · [ScreenLifecycleLogger.kt](https://github.com/DITEKmax/SubTrack/blob/lab-2/app/src/main/java/com/ditekmax/subtrack/ScreenLifecycleLogger.kt).

### 3. Network requests and pagination

Ktor Client sends HTTP requests and deserializes JSON with Kotlin Serialization. Subscriptions are loaded in batches of five. The response provides `nextOffset` for the next batch; `null` marks the end of the list.

The UI supports loading, errors, retries, refresh, and loading the next batch.

Code: [SubscriptionService.kt](https://github.com/DITEKmax/SubTrack/blob/lab-3/app/src/main/java/com/ditekmax/subtrack/network/SubscriptionService.kt) · [Subscription.kt](https://github.com/DITEKmax/SubTrack/blob/lab-3/app/src/main/java/com/ditekmax/subtrack/model/Subscription.kt) · [ContentFragment.kt](https://github.com/DITEKmax/SubTrack/blob/lab-3/app/src/main/java/com/ditekmax/subtrack/ContentFragment.kt).

#### Demo API

An HTTP API serving demonstration subscriptions is deployed on Cloudflare Workers:

```http
GET https://subtrack-api.wolterfoundation.workers.dev/subscriptions?limit=5&offset=0
```

The response contains an `items` array and a `nextOffset` cursor for the next batch. Each subscription includes `id`, `name`, `price`, `period`, `paymentDate`, and `icon`.

### 4. Preferences, files, and backups

The theme and accent are stored in SharedPreferences. Language and text scale are stored in Preferences DataStore.

Once all batches have loaded, MediaStore creates a JSON snapshot at `Download/subtrack_4.txt`. Settings display its name, location, size, and date added. Before deletion, its contents are copied to `filesDir`; restoring recreates the file in Downloads.

Subscriptions can also be viewed offline from the exported file or its private backup.

Code: [AppearancePreferences.kt](https://github.com/DITEKmax/SubTrack/blob/lab-4/app/src/main/java/com/ditekmax/subtrack/AppearancePreferences.kt) · [AppearanceDataStore.kt](https://github.com/DITEKmax/SubTrack/blob/lab-4/app/src/main/java/com/ditekmax/subtrack/AppearanceDataStore.kt) · [SubscriptionExport.kt](https://github.com/DITEKmax/SubTrack/blob/lab-4/app/src/main/java/com/ditekmax/subtrack/storage/SubscriptionExport.kt) · [SubscriptionFileDetails.kt](https://github.com/DITEKmax/SubTrack/blob/lab-4/app/src/main/java/com/ditekmax/subtrack/SubscriptionFileDetails.kt).

### 5. Local storage with Room

Subscriptions are stored in the `subscriptions` table of `subtrack.db`. The DAO provides read, upsert, update, and delete operations.

The UI observes the table through `Flow` and `collectAsStateWithLifecycle`. When local data exists, the list opens without a network request. Refresh is triggered by the user: the first page replaces the table within a transaction, and subsequent pages are added with `@Upsert`.

Database Inspector can be used to change records and observe the list updating without restarting the application.

Code: [Subscription.kt](https://github.com/DITEKmax/SubTrack/blob/lab-5/app/src/main/java/com/ditekmax/subtrack/model/Subscription.kt) · [SubscriptionDao.kt](https://github.com/DITEKmax/SubTrack/blob/lab-5/app/src/main/java/com/ditekmax/subtrack/storage/SubscriptionDao.kt) · [SubscriptionDatabase.kt](https://github.com/DITEKmax/SubTrack/blob/lab-5/app/src/main/java/com/ditekmax/subtrack/storage/SubscriptionDatabase.kt) · [SubscriptionRepository.kt](https://github.com/DITEKmax/SubTrack/blob/lab-5/app/src/main/java/com/ditekmax/subtrack/storage/SubscriptionRepository.kt) · [ContentFragment.kt](https://github.com/DITEKmax/SubTrack/blob/lab-5/app/src/main/java/com/ditekmax/subtrack/ContentFragment.kt).

### 6. Unit and instrumented testing

Four test classes contain **6 unit tests and 10 instrumented tests**.

Unit tests cover credential matching and the subscription model. UI tests cover registration validation, returned profile data, sign-in, list states, retry, and retaining appearance selections when navigating back between screens.

The navigation graph is extracted into `AppNavigation`. List states use fixtures, so these UI scenarios do not call the external API or perform file operations.

Code: [AuthenticationTest.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/test/java/com/ditekmax/subtrack/AuthenticationTest.kt) · [SubscriptionTest.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/test/java/com/ditekmax/subtrack/SubscriptionTest.kt) · [RegistrationFragmentTest.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/androidTest/java/com/ditekmax/subtrack/RegistrationFragmentTest.kt) · [AppNavigationTest.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/androidTest/java/com/ditekmax/subtrack/AppNavigationTest.kt) · [AppNavigation.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/main/java/com/ditekmax/subtrack/AppNavigation.kt).

## Emulator

The application is tested on a **Samsung Galaxy S24 Ultra** AVD: Android 16 (API 36.1), Google APIs `x86_64`, a 1440 × 3120 display, and 480 dpi.

The skin is available in the [official Samsung catalog](https://developer.samsung.com/galaxy-emulator-skin/galaxy-s.html).

<details>
<summary>Set up the emulator step by step</summary>

### 1. Install the SDK components

Open **Tools → SDK Manager → SDK Tools**. Make sure **Android Emulator** and **Android SDK Platform-Tools** are installed. Click **Apply** when installing components.

The current project also requires **Android SDK Platform 37**, available under **SDK Platforms**.

![SDK Tools, Android Emulator, and Platform-Tools](docs/images/emulator/sdk-tools.png)

Callouts: **1** — SDK Tools; **2** — Android Emulator; **3** — Android SDK Platform-Tools.

### 2. Download the Samsung skin

In the Samsung catalog, find **Galaxy S24 Ultra → Download Skin** and extract the ZIP into a permanent directory. You will need the nested directory containing the `layout` file.

### 3. Create a hardware profile

Open **Tools → Device Manager → + → Create Virtual Device → New hardware profile…** and replace the default field values:

| Callout | Field | Value |
|---|---|---|
| 1 | Device Name | Samsung Galaxy S24 Ultra |
| 2 | Screen size | 6.8 inch |
| 3 | Resolution | 1440 × 3120 px |

![Hardware profile fields](docs/images/emulator/hardware-profile.png)

### 4. Attach the skin

Scroll to **Default Skin**. Click the folder icon (**1**), select the extracted directory containing `layout`, then click **Finish** (**2**).

![Default Skin folder selection and Finish](docs/images/emulator/default-skin.png)

### 5. Select the system image

Select the new profile in the device list and click **Next**. On the **Configure virtual device** page, select:

- **1 — API:** Android 16, API 36.1;
- **2 — Services:** Google APIs;
- **3 — System Image:** Google APIs Intel x86_64 Atom System Image;
- **4 — Finish:** complete AVD creation. The wizard will offer to download the image if it is not installed.

![Android 16 and Google APIs x86_64 selection](docs/images/emulator/system-image.png)

### 6. Start the device

In **Device Manager**, click **▶** next to the new AVD. Once Android has booted, select the device in the Android Studio toolbar, switch the run configuration to **app**, and click **Run**.

To display the Samsung frame, open **Settings → Tools → Emulator**, turn off **Launch in the Running Devices tool window**, and restart the AVD. See the [official Samsung skin setup guide](https://developer.samsung.com/galaxy-emulator-skin/guide.html).

</details>

## Design

The interface uses light and dark palettes, three radial background gradients, and cards with fine borders, gradient highlights, and soft shadows.

### Color tokens

Base values with the default accent:

| Token | Light | Dark |
|---|---|---|
| Background | `#F0F2F7` | `#121C2A` |
| Surface | `#FBFCFE` | `#26354A` |
| Input field | `#FFFFFF` | `#1C293A` |
| Primary text | `#1B2C3C` | `#E8F1F7` |
| Secondary text | `#4C5C70` | `#B6C7D6` |
| Primary accent | `#0C6D72` | `#83DDD2` |
| Secondary accent | `#70499C` | `#C1A6EB` |
| Error | `#B3324F` | `#FFA3B6` |

### Typography

The typeface is **Geologica Variable**, configured with weights `400`, `750`, and `800`.

| Style | Size / line height | Weight |
|---|---|---|
| `headlineMedium` | 28 / 36 sp | 800 |
| `titleSmall` | 14 / 20 sp | 750 |
| `bodyLarge` | 16 / 24 sp | 400 |
| `bodyMedium` | 14 / 20 sp | 400 |
| `bodySmall` | 12 / 16 sp | 400 |
| Subscription name and price | 13 / 16.9 sp | 750 |

Text scale options: `100%`, `115%`, `130%`.

### Component dimensions

| Component | Dimensions |
|---|---|
| Horizontal screen padding | 21–22 dp |
| Subscription card | 19 dp radius, 12 dp padding, 77 dp minimum height |
| Card spacing | 9 dp |
| Authentication fields | 26 dp radius, 52 dp minimum height |
| Primary authentication button | 26 dp radius, 52 dp minimum height |

Sources: [Color.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/main/java/com/ditekmax/subtrack/ui/theme/Color.kt) · [Type.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/main/java/com/ditekmax/subtrack/ui/theme/Type.kt) · [Theme.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/main/java/com/ditekmax/subtrack/ui/theme/Theme.kt) · [Background.kt](https://github.com/DITEKmax/SubTrack/blob/lab-6/app/src/main/java/com/ditekmax/subtrack/ui/theme/Background.kt).

## Running tests

Run these commands in PowerShell from the project root. Instrumented tests require a running emulator or a connected device.

Run the appearance selection and back-navigation scenario:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=com.ditekmax.subtrack.AppNavigationTest#appearanceSelectionsRemainAfterBackNavigation"
```

Run the full unit and instrumented test suites:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

Open the HTML reports after the full run:

```powershell
Invoke-Item ".\app\build\reports\tests\testDebugUnitTest\index.html"
Invoke-Item ".\app\build\reports\androidTests\connected\debug\index.html"
```
