# Features

Everything Nobitu does today, screen by screen.

## Calls

The first thing you see. Your call history, deduplicated into one row per person and sorted newest first.

<img src="public/screenshots/calls.png" width="300" alt="Calls tab">

- One row per person, not one row per call. The count next to the timestamp tells you how many times you have spoken.
- Pinned people sit in their own section at the top, above a `Call logs` heading. Pins survive restarts.
- A pinned person shows up even if they have no recent call at all.
- Long press a row for Pin, Copy number, WhatsApp and Call.
- Drag a pinned row up or down to change its order.
- Tap the row to open that person's recordings. Tap the phone icon on the right to call them.
- Names come from your contacts only. A number you never saved stays a number.

## Search

<img src="public/screenshots/search.png" width="300" alt="Search page">

- Opens from the Search button next to the title.
- Matches names and numbers at the same time, so `98` and `Ali` both work.
- A to Z rail down the right edge jumps straight to a letter.
- Sort by name ascending, name descending, or most contacted.
- Pins here are the same pins as on the Calls tab.
- Lists page after 50 rows so long histories stay responsive.

## Dialpad

<img src="public/screenshots/dialpad.png" width="300" alt="Dialpad"> <img src="public/screenshots/dialpad-suggestions.png" width="300" alt="Dialpad with suggestions">

- Opens from the floating button on the Calls tab, into the same search page.
- Suggestions narrow as you type, above a pad that stays put.
- Long press zero for a plus.
- The call key dials what you typed when it is all digits, otherwise it calls the first match.
- The right key changes with context: backspace while there is text, chevron down when empty to fold the pad away, chevron up to bring it back.
- The left key switches to the normal text keyboard when you would rather type a name.
- The person icon opens the system contact editor, already filled in with whatever you typed.
- Calls go out through Telecom, so your default SIM setting is respected and dual SIM phones still get the picker.

## Contacts tools

Settings, Contacts.

- Export every contact to one `.vcf` file you pick the location of.
- Import a `.vcf` file. Contacts whose number is already saved are skipped, so importing twice is safe.
- Merge duplicates: finds contacts that share a number (any format or country prefix) or have the exact same name, shows a preview, then joins them. Nothing is deleted, and the contacts app can split them again.
- Needs the Contacts permission (read and write), asked the first time you use a tool.

## Recordings

<img src="public/screenshots/recordings.png" width="300" alt="Recordings">

- Every saved call, newest first, with duration and timestamp.
- Filter by date range from the All dates button.
- Tap to play in a bottom sheet with scrubbing, skip, repeat and shuffle.
- Share or delete from the row menu.
- Files are named from a template you control, using date, direction, number and name.

## What never gets saved

A recording you did not actually have is just clutter, so Nobitu throws it away. After every call it checks the call log and deletes the file when the call was missed, rejected, blocked, answered on another device, or connected for zero seconds. The reason shows up in the toast and in the log. If the outcome cannot be read, the recording is kept rather than risk losing something real.

## Dashboard

<img src="public/screenshots/dashboard.png" width="300" alt="Dashboard"> <img src="public/screenshots/dashboard-status.png" width="300" alt="Dashboard status">

- Activity heatmap across the last seventeen weeks, with your busiest day called out.
- Totals for all recordings, this week, storage used and busiest day.
- Live status for Shizuku and the recorder, plus the save folder and device details.

## Logs

<img src="public/screenshots/logs.png" width="300" alt="Logs">

- Written to a file, not held in memory, so the history covers the times the app was closed or killed.
- Copy, clear or export the whole log.
- Self trimming, so it never grows without limit.

## Settings

<img src="public/screenshots/settings.png" width="300" alt="Settings">

- Recording folder and file name template.
- Toggles for incoming and outgoing auto record, vibration and navigation labels.
- Whitelist of numbers that are never recorded.
- Ten colour themes, light and dark.
- Permissions screen that walks every grant in order from one button, or re-asks a single one when you tap its row.
