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

// Source: Room database setup, https://developer.android.com/training/data-storage/room
// Source: Single shared instance (singleton) and background executor: Claude (AI tool)
// Written by: J.I.Shamalee (base class and Transaction table).
// Category table and categoryDao added by: S.Sathusha

/*
 * AppDatabase
 * The single Room database for the whole app (stored on the phone in SQLite).
 * Every feature reads and writes through this class:

 * The version number must go up whenever a table or column changes.
 */
@Database(entities = {Transaction.class, Category.class}, version = 3)
public abstract class AppDatabase extends RoomDatabase {

    // Room writes the code behind these methods from the @Dao interfaces
    public abstract TransactionDao transactionDao();

    public abstract CategoryDao categoryDao();

    // Runs database work off the main thread
    // (two background threads, so a slow query never freezes the screen)
    public static final ExecutorService databaseExecutor = Executors.newFixedThreadPool(2);

    // The one shared copy of the database
    private static AppDatabase instance;

    // Returns the shared database; it is created the first time this is called.
    // synchronized = two threads cannot create it at the same time
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "expense_tracker_db")
                    // If the version changes and no migration is written, Room deletes and
                    // rebuilds the database instead of crashing. Acceptable for this
                    // project because the data is dummy data; a real app would use migrations.
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}