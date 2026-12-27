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
  <!-- <img width="306" height="544" alt="2b8afab7-7f5d-4417-ad81-35e103e55f23" src="https://github.com/user-attachments/assets/d1642a10-1c0d-4295-9808-689f1530be81" align="left" hspace="40"/> --!>

  Core Creation Flow: Stepping through the multi-step wizard to create a custom entry (such as the Bottomless Mug of Holding), saving to Room, and returning to the library with the bottom navigation highlight synced.
<table>
  <tr>
    <td width="30"></td>
    <td width="320">
      <img width="306" height="544" alt="Item Creation Flow" src="https://github.com/user-attachments/assets/d1642a10-1c0d-4295-9808-689f1530be81" />
    </td>
    <td width="40"></td>
    <td width="320" valign="top">
      <br>
      <h3>Create Custom Items</h3>
      <p>
        Users can add new items through a guided 4-step wizard. Enter an item name, navigate seamlessly between steps, and save entries directly to your library.
      </p>
    </td>
  </tr>
</table>

<br clear="left"/>

