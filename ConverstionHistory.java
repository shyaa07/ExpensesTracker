package com.example.expensetracker.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

// Based on: https://developer.android.com/training/data-storage/room
// Source: Claude (AI tool), entity for the conversion_history table
// Adapted by: <your name>. Changes: <what you changed>
// Columns follow the group document (section 4). Do not rename them without telling the group.
@Entity(tableName = "conversion_history")
public class ConversionHistory {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String fromCurrency;   // e.g. "USD"
    public String toCurrency;     // e.g. "LKR"
    public double amount;         // amount typed by the user, in fromCurrency
    public double result;         // converted amount, in toCurrency
    public String date;           // yyyy-MM-dd
}
