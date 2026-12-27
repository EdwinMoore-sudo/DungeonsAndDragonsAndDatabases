package com.example.dungeonsdragonsdatabases;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface SpellDAO
{
    @Insert
    void insertSpell(Spell s);

    @Update
    void updateSpell(Spell s);

    @Delete
    void deleteSpell(Spell s);

    @Query("SELECT * FROM Spell WHERE spellID = :id")
    Spell getSpellByID(int id);

    @Query("SELECT * FROM Spell WHERE name = :name")
    Spell getSpellByName(String name);

    @Query("SELECT * FROM Spell")
    List<Spell> getAllSpells();
}
