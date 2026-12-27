package com.example.dungeonsdragonsdatabases;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Monster
{
    @PrimaryKey(autoGenerate = true)
    private int monsterID;
    private boolean isCustom;
    private String name;
    private String armorClass;
    private String hP;
    private String saveThrow;
    private String dmgImun;
    private String conImun;
    private String language;
    private String challenge;
    private String prof;
    private String traits;
    private String actions;
    private String description;

    public Monster(boolean isCustom, String[] data)
    {
        this.isCustom = isCustom;

        name = data[0];
        armorClass = data[1];
        hP = data[2];
        saveThrow = data[3];
        dmgImun = data[4];
        conImun = data[5];
        language = data[6];
        challenge = data[7];
        prof = data[8];
        traits = data[9];
        actions = data[10];
        description = data[11];
    }

    public Monster()
    {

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

    public String getArmorClass() {
        return armorClass;
    }

    public void setArmorClass(String armorClass) {
        this.armorClass = armorClass;
    }

    public String getSaveThrow() {
        return saveThrow;
    }

    public void setSaveThrow(String saveThrow) {
        this.saveThrow = saveThrow;
    }

    public String getDmgImun() {
        return dmgImun;
    }

    public void setDmgImun(String dmgImun) {
        this.dmgImun = dmgImun;
    }

    public String getConImun() {
        return conImun;
    }

    public void setConImun(String conImun) {
        this.conImun = conImun;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getChallenge() {
        return challenge;
    }

    public void setChallenge(String challenge) {
        this.challenge = challenge;
    }

    public String getProf() {
        return prof;
    }

    public void setProf(String prof) {
        this.prof = prof;
    }

    public String getTraits() {
        return traits;
    }

    public void setTraits(String traits) {
        this.traits = traits;
    }

    public String getActions() {
        return actions;
    }

    public void setActions(String actions) {
        this.actions = actions;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getMonsterID() {
        return monsterID;
    }

    public void setMonsterID(int monsterID) {
        this.monsterID = monsterID;
    }

    public String getHP() {
        return hP;
    }

    public void setHP(String hP) {
        this.hP = hP;
    }
}
