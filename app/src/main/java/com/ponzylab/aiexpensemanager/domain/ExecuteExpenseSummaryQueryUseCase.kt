package com.ponzylab.aiexpensemanager.domain

import com.ponzylab.aiexpensemanager.repo.ExpenseRepo
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import com.google.firebase.ai.type.FunctionResponsePart
import javax.inject.Inject

class ExecuteExpenseSummaryQueryUseCase @Inject constructor(private val expenseRepo: ExpenseRepo) {
    suspend operator fun invoke(args: Map<String, JsonElement>): FunctionResponsePart {
        val query = args["query"]?.jsonPrimitive?.content ?: return FunctionResponsePart(FunctionNames.RUN_EXPENSE_SUMMARY_QUERY, JsonObject(emptyMap()))
        val params: List<String>? = args["parameters"]?.jsonArray?.map { it.jsonPrimitive.content }
        val result = expenseRepo.runDynamicSummaryQuery(query, params ?: listOf())
        return FunctionResponsePart(
            FunctionNames.RUN_EXPENSE_SUMMARY_QUERY,
            JsonObject(
                mapOf(
                    "result" to JsonPrimitive(result)
                )
            )
        )
    }
}
