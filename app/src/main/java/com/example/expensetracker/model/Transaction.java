package com.example.expensetracker.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

// Based on: https://developer.android.com/training/data-storage/room
@Entity(tableName = "transactions")
public class Transaction {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public double amount;
    public String type;      // "income" or "expense"
    public String category;  // stored as the category name
    public String date;      // yyyy-MM-dd
    public String note;
    public String paymentMethod;   // "Cash", "Card" or "Bank transfer"
}