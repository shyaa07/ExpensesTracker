package com.example.expensetracker.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.expensetracker.model.CategoryTotal;
import com.example.expensetracker.model.Transaction;
import java.util.List;

// Sources:
// - Room DAO pattern: https://developer.android.com/training/data-storage/room/accessing-data
// - SQL queries (SUM, COUNT, GROUP BY, LIKE, COALESCE): https://www.sqlite.org/lang.html
// - Claude (AI tool): original queries and later additions (code pattern and guidance)


/*
 * TransactionDao (Data Access Object)
 * Lists every question the app can ask the "transactions" table.
 * Room reads the @Query text and writes the database code for each method.
 * Dates are stored as text in the form yyyy-MM-dd, so comparing them as text
 * (date >= '2026-11-01') puts them in the correct order.
 */
@Dao
public interface TransactionDao {

    // ---------- Basic CRUD (Member 1: Transactions) ----------

    // Adds a new row (Create)
    @Insert
    void insert(Transaction t);

    // Changes an existing row, matched by its id (Update)
    @Update
    void update(Transaction t);

    // Removes a row (Delete)
    @Delete
    void delete(Transaction t);

    // All transactions, newest date first; the id breaks ties (Read)
    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    List<Transaction> getAll();

    // Only "income" or only "expense" transactions (used by the list filter)
    @Query("SELECT * FROM transactions WHERE type = :type ORDER BY date DESC, id DESC")
    List<Transaction> getByType(String type);

    // One transaction by its id (used to fill the Edit form)
    @Query("SELECT * FROM transactions WHERE id = :id")
    Transaction getById(int id);

    // ---------- Totals for the Home screen ----------

    // Sum of all amounts of one type; IFNULL gives 0 instead of null when there are no rows
    @Query("SELECT IFNULL(SUM(amount), 0) FROM transactions WHERE type = :type")
    double getTotalByType(String type);

    // Same, but only from a start date onwards (for Today / This Week / This Month)
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = :type AND date >= :startDate")
    double getTotalByTypeSince(String type, String startDate);

    // The 5 newest transactions (for a "recent transactions" list)
    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC LIMIT 5")
    List<Transaction> getRecent();

    // ---------- Spending by category (overlaps with Member 2's summary) ----------

    // The category with the highest spending since a date (GROUP BY adds up each category)
    @Query("SELECT category FROM transactions WHERE type = 'expense' AND date >= :startDate GROUP BY category ORDER BY SUM(amount) DESC LIMIT 1")
    String getTopExpenseCategory(String startDate);

    // Total spent in one category since a date
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = 'expense' AND category = :category AND date >= :startDate")
    double getCategoryTotalSince(String category, String startDate);

    // The 3 biggest spending categories since a date; returns category + total as CategoryTotal objects
    @Query("SELECT category, SUM(amount) AS total FROM transactions WHERE type = 'expense' AND date >= :startDate GROUP BY category ORDER BY total DESC LIMIT 3")
    List<CategoryTotal> getTopCategories(String startDate);

    // ---------- Counts ----------

    // How many transactions exist in total
    @Query("SELECT COUNT(*) FROM transactions")
    int getCount();

    // How many are income, or how many are expenses
    @Query("SELECT COUNT(*) FROM transactions WHERE type = :type")
    int getCountByType(String type);

    // Old rows saved before the payment column existed have no method, so they count as Cash
    @Query("SELECT COUNT(*) FROM transactions WHERE paymentMethod = :method OR (:method = 'Cash' AND paymentMethod IS NULL)")
    int getCountByMethod(String method);

    // ---------- Monthly figures ----------

    // Month is "yyyy-MM". Dates are stored as yyyy-MM-dd text, so LIKE matches the whole month
    // (|| '%' adds a wildcard, so "2026-11" matches every date in November 2026)
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE type = 'expense' AND date LIKE :month || '%'")
    double getExpenseTotalForMonth(String month);

    // Expense total per category for one month, biggest first
    @Query("SELECT category, SUM(amount) AS total FROM transactions WHERE type = 'expense' AND date LIKE :month || '%' GROUP BY category ORDER BY total DESC")
    List<CategoryTotal> getCategoryTotalsForMonth(String month);

}