package com.ponzylab.aiexpensemanager.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RawQuery
import androidx.sqlite.db.SupportSQLiteQuery

@Dao
interface ExpenseDao {

    @Insert
    suspend fun insertExpense(expense: Expense)

    @Query("SELECT * FROM Expense")
    suspend fun getAllExpenses(): List<Expense>

    @RawQuery
    suspend fun executeListQuery(query: SupportSQLiteQuery): List<Expense>

    @RawQuery
    suspend fun executeSummaryQuery(query: SupportSQLiteQuery): Double

    @RawQuery
    suspend fun executeQuery(query: SupportSQLiteQuery): Int
}
