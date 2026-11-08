package com.example.expensetracker.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.expensetracker.model.Transaction;
import java.util.List;

// Based on: https://developer.android.com/training/data-storage/room
@Dao
public interface TransactionDao {
    @Insert
    void insert(Transaction t);

    @Update
    void update(Transaction t);

    @Delete
    void delete(Transaction t);

    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    List<Transaction> getAll();

    @Query("SELECT * FROM transactions WHERE type = :type ORDER BY date DESC, id DESC")
    List<Transaction> getByType(String type);

    @Query("SELECT * FROM transactions WHERE id = :id")
    Transaction getById(int id);

    @Query("SELECT IFNULL(SUM(amount), 0) FROM transactions WHERE type = :type")
    double getTotalByType(String type);
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = :type AND date >= :startDate")
    double getTotalByTypeSince(String type, String startDate);

    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC LIMIT 5")
    List<Transaction> getRecent();
}