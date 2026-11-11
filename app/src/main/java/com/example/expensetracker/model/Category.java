package com.example.expensetracker.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "categories")
public class Category {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @NonNull
    public String name;

    @NonNull
    public String colour;

    public Category(@NonNull String name, @NonNull String colour) {
        this.name = name;
        this.colour = colour;
    }
}