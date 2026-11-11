package com.example.expensetracker.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.expensetracker.model.ConversionHistory;
import java.util.List;

@Dao
public interface ConversionHistoryDao {
    @Insert
    void insert(ConversionHistory h);

    @Delete
    void delete(ConversionHistory h);

    @Query("SELECT * FROM conversion_history ORDER BY id DESC")
    List<ConversionHistory> getAll();
}