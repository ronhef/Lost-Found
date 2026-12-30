# Review log

## 1 · Gradle files copied from an earlier project

- **What the agent got wrong:** its work plan took the Gradle files from the folder of an earlier project, instead of creating a new project in Android Studio.
- **How we noticed:** we read the agent's work plan before approving it, and this step looked suspicious.
- **How we fixed it:** we pointed the agent to the suspicious step and told it to check the lecture summaries and base its plan on them. Lecture 1 says Android Studio creates the project and the agent builds the features, so we created a new project with the Empty Activity template.

## 2 · New item: the keyboard hid the field in landscape

- **What the agent got wrong:** the first version of `NewItemScreen` kept Cancel and Save fixed at the bottom and scrolled only the fields. In landscape with the keyboard open, there was no room left: the field being typed in disappeared and the buttons were cut.
- **How we noticed:** the plan we approved included a check with the keyboard open. The emulator screenshot in landscape showed it.
- **How we fixed it:** the buttons now scroll together with the fields, so the field being typed in stays visible.

## 3 · New item: a fast double tap on + opened two forms

- **What the agent got wrong:** `NewItemActivity` was declared without a launch mode, so two fast taps on + could open the form twice. After a save, the second form would still be there, against `SPEC.md` ("Back never reopens the form").
- **How we noticed:** the plan we approved included a double tap check. On the emulator, the list of open Activities showed the form twice.
- **How we fixed it:** `android:launchMode="singleTop"` in the manifest. We compared taps with and without it. Two taps at almost the same moment (7 ms apart) can still open two forms, which a person cannot really do.

## 4 · New item: a failed save showed nothing in landscape

- **What the agent got wrong:** its fix for number 2 made a new bug. In landscape the user scrolls down to reach Save, and the error next to a taken id was above, out of sight. Save looked like it did nothing.
- **How we noticed:** we asked the agent to review its own code before the commit, and it reproduced this on the emulator.
- **How we fixed it:** when a save fails, a message above the buttons says "Not saved. Check the fields above."

## 5 · New item: the check of the fields was inside the screen, with no test

- **What the agent got wrong:** the code that removes spaces and looks for empty fields was written inside `NewItemScreen`. It had no test, and the edit screen would have needed a copy of it. Lecture 4 puts this kind of logic in a pure function with a unit test.
- **How we noticed:** in the same review, when the code was compared with the lectures.
- **How we fixed it:** two small functions in `Item`, `trimmed()` and `isComplete()`, with tests in `ItemTest`.

## 6 · Navigation: a quick second tap deleted the item

- **What the agent got wrong:** in the first version of the move to a `NavHost`, a screen that was fading out still got taps. Cancel and then a quick Delete deleted the item.
- **How we noticed:** in a second review of the code. The first checks on the emulator had passed, because they did not include a quick tap on another button.
- **How we fixed it:** only the screen on top of the back stack may act (`isOnTop()` in `LostFoundNavHost.kt`).
