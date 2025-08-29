package com.ponzylab.aiexpensemanager.domain

import com.ponzylab.aiexpensemanager.repo.ExpenseRepo
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import com.google.firebase.ai.type.FunctionResponsePart
import javax.inject.Inject

class ExecuteExpenseQueryUseCase @Inject constructor(private val expenseRepo: ExpenseRepo) {
    suspend operator fun invoke(args: Map<String, JsonElement>): FunctionResponsePart {
        val query = args["query"]?.jsonPrimitive?.content ?: return FunctionResponsePart(FunctionNames.RUN_EXPENSE_QUERY, JsonObject(emptyMap()))
        val params: List<String>? = args["parameters"]?.jsonArray?.map { it.jsonPrimitive.content }
        val results = expenseRepo.runDynamicQuery(query, params ?: listOf())
        val expensesJson = results.map { expense ->
            JsonObject(
                mapOf(
                    "id" to JsonPrimitive(expense.id),
                    "note" to JsonPrimitive(expense.note),
                    "amount" to JsonPrimitive(expense.amount),
                    "category" to JsonPrimitive(expense.category),
                    "date" to JsonPrimitive(expense.date)
                )
            )
        }
        return FunctionResponsePart(
            FunctionNames.RUN_EXPENSE_QUERY,
            JsonObject(
                mapOf(
                    "results" to JsonObject(
                        mapOf(
                            "expenses" to JsonPrimitive(expensesJson.toString())
                        )
                    )
                )
            )
        )
    }
}
