package com.ponzylab.aiexpensemanager.ai

import com.google.firebase.ai.type.FunctionDeclaration
import com.google.firebase.ai.type.Schema

val expenseFunctions = listOf(
    FunctionDeclaration(
        name = "add_expense",
        description = "Add a new expense record to the database",
        parameters = mapOf(
            "note" to Schema.string(nullable = true),
            "amount" to Schema.double(),
            "category" to Schema.string(),
            "date" to Schema.long("Unix timestamp in milliseconds")
        )
    ),
    FunctionDeclaration(
        name = "get_current_timestamp",
        description = "Get the current time as a Unix timestamp in milliseconds",
        parameters = emptyMap()
    ),
    FunctionDeclaration(
        name = "run_expense_query",
        description = "Run a dynamic Room query to retrieve a filtered list of expenses. Use this function when the user requests expense lists, summaries, or filtered queries (e.g., expenses by category, date range, or amount). Construct valid Room query strings and provide any required parameters.",
        parameters = mapOf(
            "query" to Schema.string(description = "Dynamic Room query string to filter expenses. Example: 'SELECT * FROM expense WHERE category = ? AND amount > ?'"),
            "parameters" to Schema.array(
                Schema.string("Optional query parameters for Room query, matching the placeholders in the query string.")
            )
        )
    ),
    FunctionDeclaration(
        name = "run_expense_summary_query",
        description = "Run a dynamic Room query to get aggregate/summary data from expenses (count, sum, average, etc.). Use this function when the user requests summary statistics like total expenses, expense count, average amount, or other aggregate calculations. Construct valid Room query strings that return a single numeric value.",
        parameters = mapOf(
            "query" to Schema.string(description = "Dynamic Room query string for aggregate operations. Example: 'SELECT COUNT(*) FROM expense WHERE category = ?' or 'SELECT SUM(amount) FROM expense WHERE date >= ?'"),
            "parameters" to Schema.array(
                Schema.string("Optional query parameters for Room query, matching the placeholders in the query string.")
            )
        )
    ),
    FunctionDeclaration(
        name = "execute_dynamic_query",
        description = "Execute DELETE or UPDATE operations on the expense table only. Use this function when the user wants to delete expenses or update expense details. Only DELETE and UPDATE operations are allowed on the expense table",
        parameters = mapOf(
            "query" to Schema.string(description = "DELETE or UPDATE query string for the expense table only. Examples: 'DELETE FROM expense WHERE id = ?' or 'UPDATE expense SET amount = ?, category = ? WHERE id = ?'. Only expense table operations are permitted."),
            "parameters" to Schema.array(
                Schema.string("Query parameters for Room query, matching the placeholders in the query string.")
            )
        )
    )
)
