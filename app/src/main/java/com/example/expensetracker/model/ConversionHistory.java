package com.example.expensetracker.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "conversion_history")
public class ConversionHistory {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String fromCurrency;   // not "from": that is an SQL keyword
    public String toCurrency;
    public double amount;
    public double result;
    public String date;           // yyyy-MM-dd
}