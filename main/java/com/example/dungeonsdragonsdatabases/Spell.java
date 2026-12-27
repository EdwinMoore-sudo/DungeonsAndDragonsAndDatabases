package com.example.dungeonsdragonsdatabases;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Spell
{
    @PrimaryKey(autoGenerate = true)
    private int spellID;
    private boolean isCustom;
    private String name;
    private String level;
    private String castTime;
    private String rangeArea;
    private String components;
    private String duration;
    private String school;
    private String attackSave;
    private String damageEffect;
    private String description;

    public Spell(boolean isCustom, String[] data)
    {
        this.isCustom = isCustom;

        name = data[0];
        level = data[1];
        castTime = data[2];
        rangeArea = data[3];
        components = data[4];
        duration = data[5];
        school = data[6];
        attackSave = data[7];
        damageEffect = data[8];
        description = data[9];
    }

    public Spell()
    {

    }

    public boolean isCustom() {
        return isCustom;
    }

    public void setCustom(boolean isCustom) {
        this.isCustom = isCustom;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getCastTime() {
        return castTime;
    }

    public void setCastTime(String castTime) {
        this.castTime = castTime;
    }

    public String getRangeArea() {
        return rangeArea;
    }

    public void setRangeArea(String rangeArea) {
        this.rangeArea = rangeArea;
    }

    public String getComponents() {
        return components;
    }

    public void setComponents(String components) {
        this.components = components;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getSchool() {
        return school;
    }

    public void setSchool(String school) {
        this.school = school;
    }

    public String getAttackSave() {
        return attackSave;
    }

    public void setAttackSave(String attackSave) {
        this.attackSave = attackSave;
    }

    public String getDamageEffect() {
        return damageEffect;
    }

    public void setDamageEffect(String damageEffect) {
        this.damageEffect = damageEffect;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getSpellID() {
        return spellID;
    }

    public void setSpellID(int spellID) {
        this.spellID = spellID;
    }
}
