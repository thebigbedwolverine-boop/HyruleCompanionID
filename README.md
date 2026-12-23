# Hyrule Companion ID

Android companion app for **The Legend of Zelda: Tears of the Kingdom**. Indonesian UI.

## Features in this build

- Peta: Sky / Surface / Depths layer selector, plus link to a full online interactive map.
- Tracker: 30 personal adventure milestones with locally saved checkboxes.
- Panduan: short Indonesian gameplay tips.
- Progres: progress for the app's 30 milestones (not the game's official completion percentage).
- Database: searchable offline reference lists for Shrines, Korok locations, equipment/items, and quests.

## Included reference data

Files are in `app/src/main/assets/totk/`:
- `shrines.csv`: 152 Shrine records, with layer, region and coordinates.
- `korok_seeds.csv`: 900 Korok location records. Some Korok puzzles reward more than one seed; this is not 1,000 separate map markers.
- `items_reference.csv`: 773 item/equipment reference records (including weapon, bow, shield and armor categories).
- `quests_full_253.csv`: complete 253 Adventure Log quest checklist: 23 Main Quests, 60 Side Adventures, 139 Side Quests, and 31 Shrine Quests. Each quest has an individual checkbox and locally saved progress in the app. Quest names and available location text are based on the Bloons1/Checklist-totk public checklist project.
- `skyview_towers.csv`, `dispensers.csv`, `shop_data.csv`: additional map/shop references.
- `catalog_reference.sql`: original SQL reference dump used to generate item and quest CSVs.

## Data sources and attribution

- Map CSV data: [alshival/totk-map](https://github.com/alshival/totk-map), released under Creative Commons Attribution 1.0 (CC0 1.0).
- Item and initial quest reference data: [paiyge/TOTK-compendium](https://github.com/paiyge/TOTK-compendium). Full 253-quest checklist reference: [Bloons1/Checklist-totk](https://github.com/Bloons1/Checklist-totk). Underlying game data remains subject to its original sources.
- Full interactive map reference: [ZeldaCollection](https://zeldacollection.de/en/walkthroughs/tears-of-the-kingdom/tears-of-the-kingdom-interactive-map/).

This is an independent fan-made companion and is not affiliated with or endorsed by Nintendo. Game names and content belong to their respective owners.

## Build

GitHub Actions builds the debug APK on pushes to `main`. Open the repository's Actions tab and download the `Hyrule-Companion-ID-debug-apk` artifact from a successful run.
