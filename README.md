# CampusFind — NSUT Lost & Found

A desktop lost-and-found board for NSUT, built with Java Swing and the Java standard library. Redesigned UI: gradient hero with built-in search, animated stat cards, category filter chips, rounded listing cards with hover glow, vector icons (identical on every OS), styled dialogs, toast messages, a responsive 1-4 column grid and a polished light/dark theme. No SQL, network service, or third-party library is required.

## Run on a Mac (Intel x64 or Apple silicon)

Install JDK 17 or newer. In Terminal, move to the project folder, compile, then run:

```sh
cd path/to/CampusFind
mkdir -p out
javac -d out $(find src/main/java -name '*.java')
java -cp out edu.campusfind.app.CampusFindApp
```

If macOS reports `Operation not permitted`, allow Terminal (or iTerm) to access Documents in **System Settings → Privacy & Security → Files & Folders**, then quit and reopen Terminal.

## Features

- NSUT campus locations, including the Central Library, Administrative Building, Student Activity Centre, Sports Complex, Main Auditorium, Central Fountain, Main Gate, Academic Block, canteen, hostels, Shopping Complex, and Medical Facility
- Search by item, details, and campus location; filter by category and listing status
- Post items, contact the finder, and mark items claimed
- Sample listings on first run and local persistence at `~/.campusfind/items.dat`

Compile requirement: Java 17 or newer. Project layout is under `src/main/java/edu/campusfind`.

## UI code map

- `ui/Theme.java` colours + fonts (light/dark)
- `ui/Icons.java` vector icons
- `ui/Ui.java` buttons, inputs, cards, layouts
- `ui/Dialogs.java` post-item and contact dialogs
- `ui/MainFrame.java` main window
