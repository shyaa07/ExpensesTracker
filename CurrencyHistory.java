package com.example.expensetracker.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.expensetracker.model.ConversionHistory;

import java.util.List;

// Based on: https://developer.android.com/training/data-storage/room
// Source: Claude (AI tool), DAO for conversion_history
// Adapted by: <your name>. Changes: <what you changed>
@Dao
public interface ConversionHistoryDao {
    @Insert
    void insert(ConversionHistory item);

    @Delete
    void delete(ConversionHistory item);

    // Newest first. Dates are yyyy-MM-dd text, so sorting by text works.
    @Query("SELECT * FROM conversion_history ORDER BY date DESC, id DESC")
    List<ConversionHistory> getAll();

    @Query("DELETE FROM conversion_history")
    void deleteAll();
}
