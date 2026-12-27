package com.example.dungeonsdragonsdatabases;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Monster.class, Item.class, Spell.class}, version = 1)

public abstract class DDHandlingDatabase extends RoomDatabase
{
    public abstract MonsterDAO monsterDAO();

    public abstract ItemDAO itemDAO();

    public abstract SpellDAO spellDAO();


    private static volatile DDHandlingDatabase INSTANCE;

    /**
     * Resturns the single shared instance of the Room database, this will
     * also keep multiple threads from building multiple copies of this db. -T
     */
    public static DDHandlingDatabase getInstance(Context context)
    {
        if (INSTANCE == null)
        {
            synchronized (DDHandlingDatabase.class)
            {
                if (INSTANCE == null)
                {
                    // Use applicationContext so the database isn't tied to a single
                    // Activiy or Fragment -T
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    DDHandlingDatabase.class, "dnd_database")
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}