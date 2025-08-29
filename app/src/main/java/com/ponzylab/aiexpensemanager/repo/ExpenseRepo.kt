package com.ponzylab.aiexpensemanager.repo

import androidx.sqlite.db.SimpleSQLiteQuery
import com.ponzylab.aiexpensemanager.data.AppDatabase
import com.ponzylab.aiexpensemanager.data.Expense
import javax.inject.Inject


class ExpenseRepo @Inject constructor(appDatabase: AppDatabase) {

    private val expenseDao = appDatabase.expenseDao()

    suspend fun insertExpense(expense: Expense) {
        expenseDao.insertExpense(expense)
    }

    suspend fun getAllExpenses(): List<Expense> {
        return expenseDao.getAllExpenses()
    }

    suspend fun runDynamicQuery(query: String, args: List<String>): List<Expense> {
        val sqlQuery = SimpleSQLiteQuery(query, args.toTypedArray())
        return expenseDao.executeQuery(sqlQuery)
    }
}