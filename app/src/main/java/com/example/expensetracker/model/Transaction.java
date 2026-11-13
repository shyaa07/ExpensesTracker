package com.example.expensetracker.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

// Source: Room entity pattern, https://developer.android.com/training/data-storage/room/defining-data
// Written by: J.I.Shamalee (Member 1).

// One row in the "transactions" table: a single income or expense
@Entity(tableName = "transactions")
public class Transaction {
    @PrimaryKey(autoGenerate = true)   // Room gives each new row the next id automatically
    public int id;
    public double amount;
    public String type;      // "income" or "expense"
    public String category;  // stored as the category name
    public String date;      // yyyy-MM-dd
    public String note;
    public String paymentMethod;   // "Cash", "Card" or "Bank transfer"
}