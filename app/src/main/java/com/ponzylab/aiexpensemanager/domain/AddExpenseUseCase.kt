package com.ponzylab.aiexpensemanager.domain

import com.ponzylab.aiexpensemanager.data.Expense
import com.ponzylab.aiexpensemanager.repo.ExpenseRepo
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import com.google.firebase.ai.type.FunctionResponsePart
import javax.inject.Inject

class AddExpenseUseCase @Inject constructor(private val expenseRepo: ExpenseRepo) {
    suspend operator fun invoke(args: Map<String, JsonElement>): FunctionResponsePart {
        expenseRepo.insertExpense(
            Expense(
                note = args["note"]?.jsonPrimitive?.content.orEmpty(),
                amount = args["amount"]!!.jsonPrimitive.double,
                category = args["category"]!!.jsonPrimitive.content,
                date = args["date"]?.jsonPrimitive?.long ?: System.currentTimeMillis()
            )
        )
        return FunctionResponsePart(
            FunctionNames.ADD_EXPENSE,
            JsonObject(
                mapOf(
                    "status" to JsonObject(
                        mapOf(
                            "success" to JsonPrimitive(true)
                        )
                    )
                )
            )
        )
    }
}
