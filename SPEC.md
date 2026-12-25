# Lost & Found, assignment 2

Goal: a simple board of lost and found items.
Users: Colman students who lose or find things on campus.

An item has, in this order: title, id (text, unique), contact phone, location (where it was lost or found), returned (yes / no). Every item shows the same static picture.
Every screen has a title bar, with a back arrow except on the list. Buttons sit at the bottom, the picture at the top.

## Must have

1. **Items list:** every item, each row with picture, title, id and a returned checkbox. Tapping the checkbox changes the status without opening the item. Tapping the row opens the details. A + button at the bottom right opens New item. An empty list shows a message.
2. **New item:** a form for all the fields, returned not checked at first. Buttons: Cancel, Save. Save returns to the list.
3. **Item details:** all the fields of the selected item, read-only, and an Edit button.
4. **Edit item:** changes any field, including the id. Buttons: Cancel, Delete, Save. Save and Cancel return to the details, Delete to the list.

## Rules

- Title, id, phone and location are required. A field that is empty or only spaces shows an error and nothing is saved.
- An id that another item already uses shows an error and nothing is saved.
- After an edit, the list and the details show the new values, also after rotation. Changing the id never creates a second item.
- Leaving a form with Cancel or Back saves nothing.
- If an item is not found, the screen shows a message and does not crash.
- Data lives in memory only and is gone when the app closes.

## Out of scope

Real database, network, login, camera, gallery, GPS, search.

## Done when

- It builds, and all four screens work on the emulator.
- Text typed in a form survives rotation.
- After a save or a delete, Back never reopens the form or a deleted item.
- We can both explain every line without the agent.
