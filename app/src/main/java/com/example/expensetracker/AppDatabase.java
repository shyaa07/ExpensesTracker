package com.example.expensetracker;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.expensetracker.dao.CategoryDao;
import com.example.expensetracker.dao.TransactionDao;
import com.example.expensetracker.model.Category;
import com.example.expensetracker.model.Transaction;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;



@Database(
        entities = {Transaction.class, Category.class},
        version = 3,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract TransactionDao transactionDao();

    public abstract CategoryDao categoryDao();

    public static final ExecutorService databaseExecutor =
            Executors.newFixedThreadPool(2);

    private static AppDatabase instance;

    private static final Migration MIGRATION_2_3 =
            new Migration(2, 3) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                    database.execSQL(
                            "CREATE TABLE IF NOT EXISTS `categories` (" +
                                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                    "`name` TEXT NOT NULL, " +
                                    "`colour` TEXT NOT NULL)"
                    );
                }
            };

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "expense_tracker_db"
                    )
                    .addMigrations(MIGRATION_2_3)
                    .build();
        }

        return instance;
    }
}