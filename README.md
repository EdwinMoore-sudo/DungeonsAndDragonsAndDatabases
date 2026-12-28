![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=flat-square&logo=android&logoColor=white)
![Room](https://img.shields.io/badge/Room_Database-4285F4?style=flat-square&logo=sqlite&logoColor=white)
![Material 3](https://img.shields.io/badge/Material_3-757575?style=flat-square&logo=materialdesign&logoColor=white)

# D&D&D - Encyclopedia Android App
## A local Android reference and homebrew manager for D&D items, spells, and monsters.

<br>
<div align="center">
<img width="360" height="640" alt="6a976369-9a52-4e1f-bb52-2be7d4c47a22" src="https://github.com/user-attachments/assets/cd9981d6-a804-4244-8ce3-1fd74cdae2bc" />
</div>
<br>

This project was created during Fall 2026 as a semester-long group project for CEN 4360 (Mobile Development), where I served as the project lead. At the start of the semester, our team conducted stakeholder interviews and put together a planning document to define our scope, then designed an ERD and business rules to guide development. While we weren't able to finish every feature in our original scope before the semester ended, I continued working on the app in the following weeks to complete those remaining goals.

Users can browse built-in D&D reference entries and step through them one at a time, or create, edit, and delete their own custom items, spells, and monsters. Guided multi-step forms preserve input across navigation, validate required fields, and immediately sync changes back to the detail views and local Room database.

## Features
- ### Step-by-Step Creation Wizards

<div align="center">
<table>
  <tr>
    <td width="306">
      <img width="288" height="512" alt="Core Creation Flow" src="https://github.com/user-attachments/assets/d1642a10-1c0d-4295-9808-689f1530be81" />
    </td>
    <td width="306" valign="top">
      <br>
      <h3>Core Creation Flow</h3>
      <p>
        Stepping through the multi-step wizard to create a custom entry (such as the Bottomless Mug of Holding), saving to Room, returning to the library, and viewing entry after its creation.
      </p>
    </td>
  </tr>

  <tr>
    <td width="306">
      <img width="288" height="512" alt="Validation and Guardrails" src="https://github.com/user-attachments/assets/e8a186f3-ed7d-4ae7-9152-edf371300468" />
    </td>
    <td width="306" valign="top">
      <br>
      <h3>Validation & Guardrails</h3>
      <p>
        Catching missing required names and prompting before saving blank optional fields with a themed Material 3 dialog before finishing the entry.
      </p>
    </td>
  </tr>
  
</table>

<div align="left">
  
- ### Detail Pager & Inline Editing

<div align="center">
<table>
  <tr>
    <td width="306">
       <img width="306" height="544" alt="Pager and Custom only Controls" src="https://github.com/user-attachments/assets/7ceba35b-c592-4f22-9260-1ca91bd8d322" />
   </td>
    <td width="306" valign="top">
      <br>
      <h3>Pager & Custom-Only Controls</h3>
      <p>
        Stepping through entries with Next/Prev and showing Edit/Delete actions restricted to custom homebrew records rather than built-in entries.
      </p>
    </td>
  </tr>

  <tr>
    <td width="306">
       <img width="288" height="512" alt="Edit and Live Sync" src="https://github.com/user-attachments/assets/491a5280-8334-4aaa-a6a3-f70f89004fc7" />
    </td>
    <td width="306" valign="top">
      <br>
      <h3>Edit & Live Sync</h3>
      <p>
        Editing an existing custom entry in place and seeing the detail view refresh immediately with back-stack navigation staying in sync.
      </p>
    </td>
  </tr>

   <tr>
    <td width="320">
      <img width="288" height="512" alt="Delete Guardrail" src="https://github.com/user-attachments/assets/1f56054c-1649-4f33-9783-112735d5a187" />
    </td>
   <td width="306" valign="top">
      <br>
      <h3>Delete Guardrail</h3>
      <p>
        Confirming deletion through a themed Material 3 dialog and popping back to the library.
      </p>
    </td>

</table>

</div>
<div align="left">

## Architecture & Tech Stack

- **Language & Platform:** Java, Android SDK (`minSdk 36` / `targetSdk 37`)
- **UI & Navigation:** Activities, Fragments, Bottom Navigation Bar, back-stack synchronization, and `FragmentResult` API for passing state between screens
- **Design System:** Material 3 (`MaterialAlertDialogBuilder`, custom `themes.xml` styling, validation & confirmation dialogs)
- **Local Persistence:** Room (`DDHandlingDatabase`, entities, DAOs, pre-populated reference records vs. custom homebrew flags)
- **Background Work:** `Executors.newSingleThreadExecutor()` for off-main-thread Room database operations (such as in `HomeFragment`)

### How the Pieces Fit Together
1. **Library & Detail Views (`Entry*Fragment`):** Read reference and custom entries from Room, support stepping through records, and gate edit/delete actions to custom entries.
2. **Guided Wizards (`NE*Fragment`):** Collect multi-step input for items, spells, and monsters, preserve drafts across navigation, validate required/optional fields, and emit results back to the caller.
3. **Database Layer (`DDHandlingDatabase` & DAOs):** Separates built-in reference data from user-created records so edits/deletes stay safe and immediately refresh active views.

## Project Structure

<pre><code>src/
├── androidTest/java/com/example/dungeonsdragonsdatabases/
│   └── ExampleInstrumentedTest.java
├── main/
│   ├── AndroidManifest.xml
│   ├── java/com/example/dungeonsdragonsdatabases/
│   │   ├── MainActivity.java                 # Host activity &amp; EdgeToEdge setup
│   │   ├── HomeFragment.java                 # Entry hub &amp; Executor background work
│   │   ├── CategoryFragment.java             # Category selection view
│   │   ├── CategoryLibraryFragment.java      # Category library &amp; search/list view
│   │   ├── LibraryAdapter.java               # RecyclerView adapter for library rows
│   │   ├── EntryItemsFragment.java           # Item detail pager &amp; custom-only actions
│   │   ├── EntrySpellsFragment.java          # Spell detail pager &amp; custom-only actions
│   │   ├── EntryMonstersFragment.java        # Monster detail pager &amp; custom-only actions
│   │   ├── NEItemsFragment.java              # Multi-step item create/edit wizard
│   │   ├── NESpellsFragment.java             # Multi-step spell create/edit wizard
│   │   ├── NEMonstersFragment.java           # Multi-step monster create/edit wizard
│   │   ├── DDHandlingDatabase.java           # Room database singleton (dnd_database)
│   │   ├── Item.java / ItemDAO.java / ItemThread.java
│   │   ├── Monster.java / MonsterDAO.java / MonsterThread.java
│   │   └── Spell.java / SpellDAO.java / SpellThread.java
│   └── res/
│       ├── drawable/                         # Backgrounds, buttons, tags, PNG/XML drawables
│       ├── font/lobster.ttf
│       ├── layout/                           # Activity, fragment, wizard, and list layouts
│       ├── menu/menu_viewcreate.xml
│       ├── mipmap-*/                         # Launcher &amp; button icons across densities
│       ├── values/                           # colors.xml, strings.xml, themes.xml, fonts
│       ├── values-night/themes.xml
│       └── xml/                              # backup_rules.xml, data_extraction_rules.xml
├── test/java/com/example/dungeonsdragonsdatabases/
│   └── ExampleUnitTest.java
└── README.md</code></pre>

## Setup & Running

1. Open the project in Android Studio
2. Sync Gradle and select an emulator or physical Android device.
3. Click Run

## UX & Testing Notes

At the end of the semester, our team ran informal user evaluations on an initial build of the app (before edit and delete flows were implemented) to compare how intuitively users could **browse existing entries** versus **create custom homebrew entries**.

While browsing felt straightforward, the original custom-entry GUI caused noticeable friction—testers stalled for anywhere from **10 seconds to nearly a minute** before needing a hint. Before building out editing, I restructured custom creation into a guided **step-by-step wizard** (`NE*Fragment`) with contextual hints to help users less familiar with D&D terminology, plus validation and confirmation dialogs to prevent accidental blanks or deletions.

<div align="center">
<table>
  <tr>
    <td width="306">
      <img width="275" height="550" alt="UI 1" src="https://github.com/user-attachments/assets/0b935f15-22b8-497f-a7f2-8130df017efd" />
    </td>
    <td width="306">
      <img width="265" height="550" alt="UI 2" src="https://github.com/user-attachments/assets/cbbbfebb-e60b-4cc3-b8d3-55eb8ee1fd76" /> 
    </td>
  </tr>
</table>
