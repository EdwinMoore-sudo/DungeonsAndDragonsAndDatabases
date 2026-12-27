package com.example.dungeonsdragonsdatabases;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ItemDAO
{
    @Insert
    void insertItem(Item i);

    @Update
    void updateItem(Item i);

    @Delete
    void deleteItem(Item i);

    @Query("SELECT * FROM Item WHERE itemID = :id")
    Item getItemByID(int id);

    @Query("SELECT * FROM Item WHERE name = :name")
    Item getItemByName(String name);

    @Query("SELECT * FROM Item")
    List<Item> getAllItems();
}
