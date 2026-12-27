package com.example.dungeonsdragonsdatabases;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MonsterDAO
{
    @Insert
    void insertMonster(Monster m);

    @Update
    void updateMonster(Monster m);

    @Delete
    void deleteMonster(Monster m);

    @Query("SELECT * FROM Monster WHERE monsterID = :id")
    Monster getMonsterByID(int id);

    @Query("SELECT * FROM Monster WHERE name = :name")
    Monster getMonsterByName(String name);

    @Query("SELECT * FROM Monster")
    List<Monster> getAllMonsters();
}
