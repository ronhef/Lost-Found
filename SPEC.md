# Lost & Found, assignment 2

Goal: a simple board of lost and found items.
Users: Colman students who lose or find things on campus.

An item has, in this order on every screen: title, id (text, unique), contact phone, location (where it was lost or found), returned (yes / no).
Every item shows the same static picture.
Every screen has a title bar: Items List, New Item, Item Details, Edit Item. Every screen except the list has a back arrow. There is no three-dot menu.
Buttons sit at the bottom: + and Edit on the right; Cancel and Save on New item; Cancel, Delete and Save on Edit item. The picture is at the top of the details and of both forms.

## Must have

1. **Items list:** every item, each row with picture, title, id and a returned checkbox. Tapping the checkbox changes the status without opening the item. Tapping the row opens the details. A + button opens New item. An empty list shows a message.
2. **New item:** a form for all the fields, with returned not checked at first. Save adds the item and returns to the list. Cancel returns without saving.
3. **Item details:** all the fields of the selected item, and an Edit button. The returned status is only shown here, not changed.
4. **Edit item:** changes any field, including the id. Save, Delete and Cancel buttons. Cancel returns to the details without saving.

## Rules

- Title, id, phone and location are required. A field that is empty or only spaces shows an error and nothing is saved.
- An id that another item already uses shows an error and nothing is saved.
- After an edit, the list and the details show the new values. Changing the id updates the same item and never creates a second one.
- After a delete, the app returns to the list and the item is gone.
- Leaving a form with Cancel or Back saves nothing.
- If an item is not found, the screen shows a message and does not crash.
- Data lives in memory only and is gone when the app closes.

## Out of scope

Real database, network, login, camera, gallery, GPS, search.

## Done when

- It builds, and all four screens work on the emulator.
- Text typed in a form survives rotation.
- After a save or a delete, Back never reopens the form or a deleted item.
- Every screen is readable in dark mode and at font size 200%.
- We can both explain every line without the agent.
