package com.example.dungeonsdragonsdatabases;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Item
{
    @PrimaryKey(autoGenerate = true)
    private int itemID;

    private boolean isCustom;
    private String name;
    private String cat;
    private String rarity;
    private String desc;

    public Item() {}

    public Item(boolean isCustom, String[] data)
    {
        this.isCustom = isCustom;
        name = data[0];
        cat = data[1];
        rarity = data[2];
        desc = data[3];
    }

    public int getItemID() {
        return itemID;
    }

    public void setItemID(int itemID) {
        this.itemID = itemID;
    }

    public boolean isCustom() {
        return isCustom;
    }

    public void setCustom(boolean custom) {
        isCustom = custom;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCat() {
        return cat;
    }

    public void setCat(String cat) {
        this.cat = cat;
    }

    public String getRarity() {
        return rarity;
    }

    public void setRarity(String rarity) {
        this.rarity = rarity;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
