package com.ponzylab.aiexpensemanager.domain

import com.google.firebase.ai.type.FunctionResponsePart
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import javax.inject.Inject

class GetCurrentTimestampUseCase @Inject constructor() {
    operator fun invoke(): FunctionResponsePart {
        val timeStamp = System.currentTimeMillis()
        return FunctionResponsePart(
            FunctionNames.GET_CURRENT_TIMESTAMP,
            JsonObject(
                mapOf(
                    "timestamp" to JsonPrimitive(timeStamp)
                )
            )
        )
    }
}
