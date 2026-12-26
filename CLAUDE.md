# Lost & Found (assignment 2)

Android app. The spec is `SPEC.md`, the full brief is `a2-llms.txt`. Read both before you write code.
`a2-llms.txt` is not in git: download it from the course page into the project root. If it is missing, ask.
If they disagree with you or with each other, the brief wins.

## Course material

**Order of priority: 1. the brief (`a2-llms.txt`), 2. `SPEC.md`, 3. the lecture summaries.**
Whenever a lecture differs from the brief or from `SPEC.md`, on any topic, follow the brief and `SPEC.md`, and say where they differ.
One example, not the only case: the lectures teach one Activity with navigation and ViewModel, but this assignment needs an Activity per screen.

- The lecture summaries are in `../Android-Course-Material`, next to this repo, one text file per lecture. They are not in git. If the folder is missing, ask.
- Before you plan or add anything new, find the lectures that cover it and do it the way they teach. Name the lecture in the plan.
- When you review code, check it against the lectures too. Name the lecture in each finding that comes from one.
- If the lectures do not cover something, say so. Do not present your own idea as course material.

## Stack

- Kotlin, Jetpack Compose, Material 3. One module: `app`.
- Versions only in `gradle/libs.versions.toml`.

## Commands

- `./gradlew assembleDebug`
- `./gradlew test`

## Architecture

- Each screen is its own Activity, opened with an explicit `Intent`. The brief requires this: do not merge them into one Activity.
- Pass only the item id between Activities, never the whole item.
- The data is one in-memory model, an `object` shared by all Activities. Its list is a private `mutableStateListOf`, exposed as a read-only `List<Item>`, so screens redraw when it changes. Screens change it only through its functions.
- The model holds no Context, Activity or View.
- `Item` is a data class with `val` fields. Change an item by replacing it with a `copy`.
- An edit finds the item by its original id, because the id itself can change. The edit screen returns the new id to the details screen.
- The details screen keeps its current id in `rememberSaveable`, because after an id change the `Intent` still holds the old one.
- After a delete, the edit screen tells the details screen to close too, so the app lands on the list.
- Ids are unique. The model refuses a duplicate id, and the screen shows the error.

## UI and state

- The list is a `LazyColumn` with `key = { it.id }`.
- Typed text is kept in `rememberSaveable`.
- Screen composables take values and lambdas. The Activity handles intents and calls the model.
- No side effects in a composable body.
- Strings in `strings.xml`; colours and text styles from `MaterialTheme`.
- An id that is not found shows a message, never a crash.
- Every screen is readable in dark mode and at font size 200%.

## Never

- XML layouts, Fragments, AppCompat, Material 2
- Navigation library, ViewModel, Room or any other database, Firebase
- `!!`, `GlobalScope`, swallowed exceptions
- libraries, permissions or features that are not in `SPEC.md`
- secrets in git (`google-services.json`, keys)

## How to work

- Before a plan, new code or a review: read the brief and `SPEC.md`, then the lectures on the topic (see Course material).
- Plan first. Build one screen at a time, and run the build after each one.
- Keep the code simple: we must be able to explain every line.
- When done, list every file you changed, and say what you ran and what you did not.
- Do not write `REVIEW_LOG.md` entries on your own. We decide what goes in.
- When unsure, ask. Do not guess.
