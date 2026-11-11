package com.example.expensetracker;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.expensetracker.dao.CategoryDao;
import com.example.expensetracker.dao.TransactionDao;
import com.example.expensetracker.model.Category;
import com.example.expensetracker.model.Transaction;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Based on: https://developer.android.com/training/data-storage/room
// Version 3: added the categories table (Member 2's part)
@Database(entities = {Transaction.class, Category.class}, version = 3)
public abstract class AppDatabase extends RoomDatabase {

    public abstract TransactionDao transactionDao();

    public abstract CategoryDao categoryDao();

    // Runs database work off the main thread
    public static final ExecutorService databaseExecutor = Executors.newFixedThreadPool(2);

    private static AppDatabase instance;

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "expense_tracker_db")
                    .fallbackToDestructiveMigration() // TODO: remove before the final demo
                    .build();
        }
        return instance;
    }
}