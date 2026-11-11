package com.example.expensetracker.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.expensetracker.model.Category;
import com.example.expensetracker.model.CategoryTotal;

import java.util.List;

@Dao
public abstract class CategoryDao {

    @Query("SELECT * FROM categories ORDER BY name COLLATE NOCASE ASC")
    public abstract LiveData<List<Category>> getAllCategories();

    @Insert
    public abstract long insert(Category category);

    @Update
    public abstract int update(Category category);

    @Delete
    public abstract int delete(Category category);

    @Query("SELECT COUNT(*) FROM categories " +
            "WHERE name COLLATE NOCASE = :name AND id != :excludedId")
    public abstract int countMatchingNames(String name, int excludedId);

    @Query("SELECT COUNT(*) FROM transactions " +
            "WHERE category COLLATE NOCASE = :categoryName")
    public abstract int countTransactionsForCategory(String categoryName);

    @Query("UPDATE transactions SET category = :newName " +
            "WHERE category COLLATE NOCASE = :oldName")
    public abstract int renameCategoryInTransactions(
            String oldName, String newName
    );

    @Transaction
    public boolean saveCategory(Category category) {
        category.name = category.name.trim();

        if (category.name.isEmpty()) {
            throw new IllegalArgumentException("Enter a category name.");
        }

        if (countMatchingNames(category.name, category.id) > 0) {
            throw new IllegalArgumentException(
                    "A category with this name already exists."
            );
        }

        if (category.id == 0) {
            insert(category);
            return true;
        }

        Category existing = getById(category.id);

        if (existing == null) {
            return false;
        }

        update(category);

        renameCategoryInTransactions(existing.name, category.name);

        return true;
    }

    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    public abstract Category getById(int id);

    @Transaction
    public boolean deleteIfUnused(Category category) {
        Category existing = getById(category.id);

        if (existing == null) {
            return false;
        }

        if (countTransactionsForCategory(existing.name) > 0) {
            return false;
        }

        return delete(existing) > 0;
    }
    // Selected month's income or expenses.
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions " +
            "WHERE type = :type " +
            "AND date >= :startDate AND date < :endDate")
    public abstract LiveData<Double> observeMonthlyTotal(
            String type,
            String startDate,
            String endDate
    );

    // Selected month's spending grouped by category.
    @Query("SELECT category, SUM(amount) AS total FROM transactions " +
            "WHERE type = 'expense' " +
            "AND date >= :startDate AND date < :endDate " +
            "GROUP BY category ORDER BY total DESC")
    public abstract LiveData<List<CategoryTotal>>
    observeMonthlyCategoryTotals(
            String startDate,
            String endDate
    );
}