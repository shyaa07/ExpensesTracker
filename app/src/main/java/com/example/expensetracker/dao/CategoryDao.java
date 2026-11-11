package com.example.expensetracker.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.expensetracker.model.Category;
import java.util.List;

// Source: Claude (AI tool). Adapted by: <your name>. Changes: <what you changed>
@Dao
public interface CategoryDao {
    @Insert
    void insert(Category c);

    @Update
    void update(Category c);

    @Delete
    void delete(Category c);

    @Query("SELECT * FROM categories ORDER BY name")
    List<Category> getAll();

    @Query("SELECT COUNT(*) FROM categories")
    int getCount();
}