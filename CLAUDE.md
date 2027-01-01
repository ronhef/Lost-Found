# Lost & Found (assignment 3)

Android app. The spec is `SPEC.md`, the full brief is `a3-llms.txt`. Read both before you write code.
`a3-llms.txt` is not in git: download it from the course page into the project root. If it is missing, ask.
Assignment 3 builds on assignment 2. What `a3-llms.txt` does not change stays as in `a2-llms.txt`, also not in git.
If they disagree with you or with each other, the brief wins.

## Course material

**Order of priority: 1. the brief (`a3-llms.txt`), 2. `SPEC.md`, 3. the lecture summaries.**
Whenever a lecture differs from the brief or from `SPEC.md`, on any topic, follow the brief and `SPEC.md`, and say where they differ.
One example, not the only case: lecture 6 teaches Navigation 3 (`NavDisplay`) and rejects `NavHost`, but the brief asks for Navigation Compose with a `NavHost`.

- The lecture summaries are in `../Android-Course-Material`, next to this repo, one text file per lecture. They are not in git. If the folder is missing, ask.
- Before you plan or add anything new, find the lectures that cover it and do it the way they teach. Name the lecture in the plan.
- When you review code, check it against the lectures too. Name the lecture in each finding that comes from one.
- If the lectures do not cover something, say so. Do not present your own idea as course material.

## Stack

- Kotlin, Jetpack Compose, Material 3. One module: `app`.
- Navigation Compose, with kotlinx serialization for the routes. Lifecycle ViewModel for Compose. In tests only: kotlinx-coroutines-test.
- Versions only in `gradle/libs.versions.toml`.

## Commands

- `./gradlew assembleDebug`
- `./gradlew test`

## Architecture

Lecture 7, "Layers": screen -> ViewModel -> repository. No use cases.

- One Activity, `MainActivity`. Every screen is a destination in one `NavHost`.
- Routes are `@Serializable` types in one file, never strings. A route carries only the item id, never the whole item.
- Only the `NavHost` code uses the `NavController`. Screens get values and lambdas.
- One repository owns the items: the interface `ItemRepository`, kept by `InMemoryItemRepository`. The list goes out as a read-only `StateFlow`; ViewModels change it only through the repository's functions.
- The repository is created once, by hand, in the `Application` class. Every ViewModel gets it through its constructor. No dependency injection library.
- The repository and the ViewModels hold no Context, Activity, View or Compose type.
- `Item` is a data class with `val` fields. Change an item by replacing it with a `copy`.
- Ids are unique. The repository refuses a duplicate id, and the screen shows the error.
- An edit finds the item by its original id, because the id itself can change.
- After a saved edit, Back from the details goes to the list, and the details show the item under its new id. After a delete, the app lands on the list.

## UI and state

- Every screen has its own ViewModel: one read-only `uiState` (`StateFlow`) out, one `onEvent` in. A screen that changes nothing, like the details, has no `onEvent`. The mutable state is private.
- Read `uiState` with `collectAsStateWithLifecycle()`, never `collectAsState()`.
- What the user typed or picked is kept in the ViewModel's `SavedStateHandle`.
- What only the drawing needs, such as "is the date picker open?", stays in the composable in `rememberSaveable`.
- "Saved" is a field in `uiState`, not an event: no `SharedFlow` or `Channel` to a screen.
- Leave a form because the state says it was saved or deleted, never right after sending the event.
- Navigate only from a tap or a keyed `LaunchedEffect`. No side effects in a composable body.
- The date picker works in UTC milliseconds. Convert them with UTC, or the date moves by a day.
- All the input fields use one shared composable, so they have one design.
- The list is a `LazyColumn` with `key = { it.id }`.
- Strings in `strings.xml`; colours and text styles from `MaterialTheme`.
- An id that is not found shows a message, never a crash.
- Every screen is readable in dark mode and at font size 200%.

## Never

- A second Activity, XML layouts, Fragments, AppCompat, Material 2
- Navigation 3, string routes, Hilt, Koin, Metro, Room or any other database, Firebase
- `!!`, `GlobalScope`, swallowed exceptions
- libraries, permissions or features that are not in `SPEC.md` or in Stack above
- secrets in git (`google-services.json`, keys)

## How to work

- Before a plan, new code or a review: read the brief and `SPEC.md`, then the lectures on the topic (see Course material).
- Plan first. Build one screen at a time, and run the build after each one.
- Keep the code simple: we must be able to explain every line.
- When done, list every file you changed, and say what you ran and what you did not.
- Do not write `REVIEW_LOG.md` entries on your own. We decide what goes in.
- When unsure, ask. Do not guess.
