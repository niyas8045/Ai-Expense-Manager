package com.ponzylab.aiexpensemanager.domain

import com.ponzylab.aiexpensemanager.repo.ExpenseRepo
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import com.google.firebase.ai.type.FunctionResponsePart
import javax.inject.Inject

class ExecuteDynamicQueryUseCase @Inject constructor(private val expenseRepo: ExpenseRepo) {
    suspend operator fun invoke(args: Map<String, JsonElement>): FunctionResponsePart {
        val query = args["query"]?.jsonPrimitive?.content ?: return FunctionResponsePart(FunctionNames.EXECUTE_DYNAMIC_QUERY, JsonObject(emptyMap()))
        
        // Validate that the query is only DELETE or UPDATE on expense table
        val trimmedQuery = query.trim().uppercase()
        if (!isValidExpenseModificationQuery(trimmedQuery)) {
            return FunctionResponsePart(
                FunctionNames.EXECUTE_DYNAMIC_QUERY,
                JsonObject(
                    mapOf(
                        "error" to JsonPrimitive("Only DELETE and UPDATE operations on the expense table are allowed."),
                        "affectedRows" to JsonPrimitive(0)
                    )
                )
            )
        }
        
        val params: List<String>? = args["parameters"]?.jsonArray?.map { it.jsonPrimitive.content }
        expenseRepo.runExecuteQuery(query, params ?: listOf())
        return FunctionResponsePart(
            FunctionNames.EXECUTE_DYNAMIC_QUERY,
            JsonObject(
                mapOf(
                    "message" to JsonPrimitive("Query executed successfully")
                )
            )
        )
    }
    
    private fun isValidExpenseModificationQuery(query: String): Boolean {
        return (query.startsWith("DELETE FROM EXPENSE") || query.startsWith("UPDATE EXPENSE")) &&
               !query.contains(";") && // Prevent SQL injection with multiple statements
               !query.contains("DROP") && // Prevent destructive operations
               !query.contains("CREATE") && // Prevent schema modifications
               !query.contains("ALTER") && // Prevent schema modifications
               !query.contains("INSERT") // Only allow DELETE and UPDATE
    }
}

