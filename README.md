# Lost & Found

A simple board of lost and found items, in Kotlin and Jetpack Compose.
Assignment 2, Mobile Application Development (681180), Colman College, 2026-27.

**Screen recording (1-3 minutes):** [watch it on Google Drive](https://drive.google.com/file/d/1EcDDywzokpAOGhq3qkjX4zmKQIZRq8BX/view?usp=sharing)

## The screens

1. **Items list:** every item with its picture, title, id and a returned checkbox. Tap a row to open the item, tap + to add one.
2. **New item:** a form for a new item. Every field is required and the id must be unique.
3. **Item details:** all the fields of one item, read only.
4. **Edit item:** change any field, including the id, or delete the item.

The items are kept in memory only. The list starts empty, and the data is gone when the app closes.

## How to run it

You need Android Studio 2026.2 or newer, and an emulator or a phone with Android 13 (API 33) or newer.

1. Clone the repo:

   ```
   git clone https://github.com/ronhef/Lost-Found.git
   ```

2. In Android Studio choose **File > Open**, pick the `Lost-Found` folder, and wait for the Gradle sync to finish.
3. If Android Studio asks to install Android SDK 37, accept.
4. Choose a device and press **Run**.

From the terminal inside Android Studio:

```
./gradlew assembleDebug
./gradlew test
```

## Where things are

Everything is under `app/src/main/java/lost/and/found`.

| Path | What it holds |
| --- | --- |
| `MainActivity`, `NewItemActivity`, `ItemDetailsActivity`, `EditItemActivity` | One Activity per screen. They open each other with an `Intent` and call the model. |
| `item/` | The composables of the screens. They get values and lambdas and do not know the model. |
| `model/` | `Item`, and `Model`, the list in memory that all the screens share. |
| `ui/` | The theme, the spacing and sizes, and the preview setups. |

## More files

- [SPEC.md](SPEC.md): what the app does.
- [CLAUDE.md](CLAUDE.md): the rules for the coding agent.
- [REVIEW_LOG.md](REVIEW_LOG.md): what the agent got wrong and how we fixed it.
