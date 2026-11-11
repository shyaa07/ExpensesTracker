package com.example.expensetracker.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

// Source: Claude (AI tool), pattern from https://developer.android.com/training/data-storage/room
@Entity(tableName = "categories")
public class Category {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public String colour;   // hex text, e.g. "#1E6F5C"
}