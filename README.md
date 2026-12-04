# Daymark — Kotlin Multiplatform labs

## Lab 3: MVI, domain use cases, and `Result.map`

This `lab-3-mvi` branch continues the completed lab 4 pager. The previous post API demo now follows MVI: `AppAction` represents user intent, `AppViewModel` processes one action at a time and publishes immutable `AppState`, while `AppEvent` delivers one-time snackbar errors. The ViewModel calls domain use cases instead of API services directly. `Result.map` transforms successful API results and preserves failures; `ResultMapTest` verifies both cases.

## Lab 5: onboarding and authentication UI

Navigation 3 owns a KMP `NavBackStack` for the startup flow. `StartViewModel` uses `HasCompletedOnboardingUseCase` to choose onboarding or the sign-in route. `OnboardingViewModel` completes onboarding through a use case and `SettingsOnboardingRepository`, which stores the result in `multiplatform-settings`. The sign-in form has its own MVI state, validates both fields, and supports the expected IME actions: Next focuses the password and Done submits the form. Network sign-in is added in lab 6.

## Lab 6: network authentication

The sign-in MVI uses `LoginUseCase`, `AppAuthRepository`, and the Ktor `AuthApiService`. KSafe stores access and refresh tokens on each platform. Ktor's bearer plugin reloads stored tokens and, after an unauthorized response, calls the refresh endpoint, rotates the stored tokens, and retries the original request. A successful sign-in goes to the home route; a failed sign-in emits an `AuthEvent` that the screen presents in a snackbar.

## Lab 7: adaptive onboarding and sign-in

`isTwoPaneLayout()` reads Material 3's cross-platform `WindowSizeClass`. Compact windows keep the original single-column onboarding and sign-in flows. At the medium-width breakpoint and above, onboarding separates its swipeable illustration from the explanatory content, while sign-in separates the welcome panel from the form. The MVI actions, pager state, validation, network sign-in, and navigation remain the same in both layouts.

## Lab 8: paged, adaptive home feed

After successful sign-in, Home loads DummyJSON posts through Paging 3. The API, repository, and `ObtainPostsPageUseCase` each expose one `limit`/`skip` page, while `PostsPagingSource` converts those pages into Paging keys and errors. `PostsViewModel` exposes a cached `Pager.flow`; the Compose UI collects it as `LazyPagingItems`, supports refresh/retry, and displays append progress or failures. Compact windows navigate from the list to a detail view; medium and expanded windows present the list and selected post side by side.

## Lab 9: saved posts with Room

Home now has a bottom navigation bar with two tabs. **Feed** is the paged network list from Lab 8. **Saved** shows the result of a SQL query against a local Room 3 database. Every feed item and the detail view have a bookmark button. The first tap stores the post, the second tap deletes it. The icon is filled when the post's id is in the database and outlined when it is not. `PostsViewModel` observes the saved ids as a `Flow`, so the icons are already correct when the network list first appears.

The schema follows the DummyJSON post JSON:

| Table | Columns | Relation |
| --- | --- | --- |
| `saved_posts` | `id` (PK), `title`, `body`, `user_id`, `saved_at` | — |
| `post_reactions` | `post_id` (PK, FK → `saved_posts.id`, cascade), `likes`, `dislikes` | 1:1 |
| `post_tags` | `id` (PK, auto), `post_id` (FK, cascade), `name`; unique (`post_id`, `name`) | 1:N |

The API's `views` field is deliberately **not** stored in schema v1. Lab 10 will add it with a migration. `saved_at` is local only. The exported schema is in `shared/schemas`.

- Entities, DAOs (`SavedPostDao`, `PostReactionsDao`, `PostTagDao`), relation classes (`SavedPostWithReactions`, `SavedPostWithTags`, `SavedPostDetails`), `DaymarkDatabase`, and `expect object DaymarkDatabaseConstructor` live in `commonMain/.../data/local`.
- `getRoomDatabase(builder)` applies `BundledSQLiteDriver()` and `Dispatchers.IO`. It lives in the `nonWebMain` source set (Android, JVM, iOS) because `sqlite-bundled` has no JS/Wasm artifacts.
- `getDatabaseBuilder()` is implemented in `androidMain`, `jvmMain` (`~/.daymark/daymark.db`), and `iosMain` (Documents directory). Koin creates the database as a `single`, so the app has one instance.
- `RoomSavedPostRepository`, `ToggleSavedPostUseCase`, `ObserveSavedPostIdsUseCase`, `ObserveSavedPostsUseCase`, and `RemoveSavedPostUseCase` connect the database to `PostsViewModel` and `SavedPostsViewModel`.
- In the browser, saved posts are held in memory only (`InMemorySavedPostRepository`), so they are not kept after a reload.

Daymark is a task-list concept built in the existing Kotlin Multiplatform project. This lab adds a four-page swipeable introduction with a custom Compose theme, English and Ukrainian text, and persistent user preferences. The task list shown after onboarding is a UI preview; the REST-backed task workflow is for later labs. The earlier posts API exercise remains available through **Open previous API demo**.

The introduction can be swiped or advanced with the button. **Skip** and **Get started** save completion through `multiplatform-settings`, so it appears only on first launch. **View introduction again** reopens it. The appearance switch also persists. Language follows the device or browser locale; English is the fallback and Ukrainian is supplied in `composeResources/values-uk`.

The theme uses Literata and Manrope from [Google Fonts](https://github.com/google/fonts), bundled under the SIL Open Font License. Both support Ukrainian. Their license files are in `shared/src/commonMain/composeResources/font`. Kermit logs onboarding completion and Ktor network messages without token values.

This is a Kotlin Multiplatform project targeting Android, iOS, Web, Desktop (JVM).

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/shared](./shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./shared/src/jvmMain/kotlin)
    folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- Desktop app:
  - Hot reload: `./gradlew :desktopApp:hotRun --auto`
  - Standard run: `./gradlew :desktopApp:run`
- Web app:
  - Wasm target (faster, modern browsers): `./gradlew :webApp:wasmJsBrowserDevelopmentRun`
  - JS target (slower, supports older browsers): `./gradlew :webApp:jsBrowserDevelopmentRun`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :shared:testAndroidHostTest`
- Desktop tests: `./gradlew :shared:jvmTest`
- Web tests:
  - Wasm target: `./gradlew :shared:wasmJsTest`
  - JS target: `./gradlew :shared:jsTest`
- iOS tests: `./gradlew :shared:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html),
[Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform/#compose-multiplatform),
[Kotlin/Wasm](https://kotl.in/wasm/)…

We would appreciate your feedback on Compose/Web and Kotlin/Wasm in the public Slack channel [#compose-web](https://slack-chats.kotlinlang.org/c/compose-web).
If you face any issues, please report them on [YouTrack](https://youtrack.jetbrains.com/newIssue?project=CMP).
