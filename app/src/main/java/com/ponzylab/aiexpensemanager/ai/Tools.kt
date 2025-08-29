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
    )
)
