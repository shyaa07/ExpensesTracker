package com.example.expensetracker.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.expensetracker.model.CategoryTotal;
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

    @Query("SELECT category FROM transactions WHERE type = 'expense' AND date >= :startDate GROUP BY category ORDER BY SUM(amount) DESC LIMIT 1")
    String getTopExpenseCategory(String startDate);

    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = 'expense' AND category = :category AND date >= :startDate")
    double getCategoryTotalSince(String category, String startDate);
    @Query("SELECT category, SUM(amount) AS total FROM transactions WHERE type = 'expense' AND date >= :startDate GROUP BY category ORDER BY total DESC LIMIT 3")
    List<CategoryTotal> getTopCategories(String startDate);

    @Query("SELECT COUNT(*) FROM transactions")
    int getCount();

    @Query("SELECT COUNT(*) FROM transactions WHERE type = :type")
    int getCountByType(String type);

    // Old rows saved before the payment column existed have no method, so they count as Cash
    @Query("SELECT COUNT(*) FROM transactions WHERE paymentMethod = :method OR (:method = 'Cash' AND paymentMethod IS NULL)")
    int getCountByMethod(String method);

    // Month is "yyyy-MM". Dates are stored as yyyy-MM-dd text, so LIKE matches the whole month
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = 'expense' AND date LIKE :month || '%'")
    double getExpenseTotalForMonth(String month);

    @Query("SELECT category, SUM(amount) AS total FROM transactions WHERE type = 'expense' AND date LIKE :month || '%' GROUP BY category ORDER BY total DESC")
    List<CategoryTotal> getCategoryTotalsForMonth(String month);

}