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
<br>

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
  
</table>

<br clear="left"/>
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
      <h3>Core Creation Flow</h3>
      <p>
        Stepping through the multi-step wizard to create a custom entry (such as the Bottomless Mug of Holding), saving to Room, returning to the library, and viewing entry after its creation.
      </p>
    </td>
  </tr>

  <tr>
    <td width="306">
      <img width="306" height="544" alt="Second Feature" src="https://github.com/user-attachments/assets/e8a186f3-ed7d-4ae7-9152-edf371300468" />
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

<br>

