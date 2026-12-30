# Lost & Found, assignment 3

Goal: a simple board of lost and found items. Assignment 3 moves the assignment 2 app to one Activity with navigation, and adds a date and a time to every item.
Users: Colman students who lose or find things on campus.

An item has, in this order: title, id (text, unique), contact phone, location, returned (yes / no), date and time (when it was lost or found). Every item shows the same static picture.
Every screen has a top app bar, with a back arrow except on the list. The picture is at the top; Cancel, Delete and Save are at the bottom.

## Must have

1. **Items list:** every item, each row with picture, title, id and a returned checkbox. Tapping the checkbox changes the status without opening the item. Tapping the row opens the details. A + button in the top app bar opens New item. An empty list shows a message.
2. **New item:** a form for all the fields, returned not checked at first. Buttons: Cancel, Save. Save returns to the list.
3. **Item details:** all the fields of the selected item, read-only. An Edit button in the top app bar.
4. **Edit item:** changes any field, including the id. Buttons: Cancel, Delete, Save. Save and Cancel return to the details, Delete to the list.
5. **Success dialog:** after every save of a form, an `AlertDialog` says that the save succeeded. Closing it leaves the form. The checkbox in the list shows no dialog.
6. **Date and time:** tapping the field opens a date picker or a time picker. They are shown like 05/03/2026 (day first) and 10:15 AM.
7. **One design for every input field:** an outlined box with an icon at the start and the field's name as its label. Returned stays a checkbox.

## Rules

- Every field except returned is required. An empty field, or one with only spaces, shows an error and nothing is saved.
- An id that another item already uses shows an error and nothing is saved.
- After an edit, the list and the details show the new values, also after rotation. Changing the id never creates a second item.
- Leaving a form with Cancel or Back saves nothing. Cancel in a picker keeps the old value.
- If an item is not found, the screen shows a message and does not crash.
- Data lives in memory only and is gone when the app closes.

## Out of scope

Real database, network, login, camera, gallery, GPS, search.

## Done when

- It builds, has one Activity, and all four screens work on the emulator.
- What was typed or picked in a form, and an open dialog, survive rotation.
- After a save or a delete, Back never reopens the form or a deleted item.
- We can both explain every line without the agent.
