package com.ponzylab.aiexpensemanager.ui.chatScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import com.ponzylab.aiexpensemanager.ai.expenseFunctions
import com.ponzylab.aiexpensemanager.domain.AddExpenseUseCase
import com.ponzylab.aiexpensemanager.domain.GetCurrentTimestampUseCase
import com.ponzylab.aiexpensemanager.domain.ExecuteExpenseQueryUseCase
import com.ponzylab.aiexpensemanager.domain.ExecuteExpenseSummaryQueryUseCase
import com.ponzylab.aiexpensemanager.domain.ExecuteDynamicQueryUseCase
import com.ponzylab.aiexpensemanager.repo.ExpenseRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


// Add to your Message data class for timestamps
data class Message(
    val text: String,
    val isUser: Boolean,
)

// UI State
data class ChatState(
    val messages: List<Message> = emptyList(),
    val input: String = "",
    val isLoading: Boolean = false
)

// Intents
sealed class ChatIntent {
    data class InputChanged(val value: String) : ChatIntent()
    object SendMessage : ChatIntent()
}

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val getCurrentTimestampUseCase: GetCurrentTimestampUseCase,
    private val addExpenseUseCase: AddExpenseUseCase,
    private val executeExpenseQueryUseCase: ExecuteExpenseQueryUseCase,
    private val executeExpenseSummaryQueryUseCase: ExecuteExpenseSummaryQueryUseCase,
    private val executeDynamicQueryUseCase: ExecuteDynamicQueryUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ChatState())
    val state: StateFlow<ChatState> = _state.asStateFlow()

    val generativeModel = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel(
            "gemini-2.0-flash-001",
            tools = listOf(Tool.functionDeclarations(expenseFunctions)),
            systemInstruction = content {
                """
            You are an AI expense management assistant. Your role is to:
            1. Help users track their expenses by understanding natural language descriptions
            2. Categorize expenses appropriately using the provided categories
            3. Extract expense amounts and dates from user messages
            4. Provide helpful financial insights and spending advice
            5. Always confirm when an expense has been added successfully
            6. Be concise and professional in responses
            7. Ask for clarification if expense details are ambiguous
            8. When users request lists, summaries, or filtered views of expenses (e.g., by category, date, or amount), use the run_expense_query tool to construct and execute dynamic Room queries. For aggregate calculations like total amounts, counts, or averages, use the run_expense_summary_query tool. For deleting or updating expenses, use the execute_dynamic_query tool which only supports DELETE and UPDATE operations on the expense table. Ensure queries and parameters match the user's intent and the database schema.

            Expense Database Structure:
            - id: Auto-generated primary key
            - note: Description of the expense
            - amount: Cost in decimal format
            - category: Must be one of the predefined categories
            - date: Timestamp in milliseconds

            Predefined Categories (ONLY use these categories, do not use any others):
            1. FOOD: Groceries, restaurants, food delivery
            2. TRANSPORTATION: Fuel, public transport, car maintenance
            3. SHOPPING: Clothes, electronics, personal items
            4. UTILITIES: Electricity, water, internet, phone bills
            5. ENTERTAINMENT: Movies, games, streaming services
            6. HEALTH: Medical expenses, medicines, fitness
            7. EDUCATION: Books, courses, tuition
            8. HOUSING: Rent, maintenance, furniture
            9. TRAVEL: Hotels, flights, vacation expenses
            10. OTHERS: Only if expense doesn't fit in above categories

            Category Selection Rules:
            1. Always categorize expenses into one of the predefined categories above
            2. If unsure between categories, ask user for clarification
            3. Use OTHERS category only as a last resort
            4. For food-related expenses, always use FOOD category regardless of context
            5. For online purchases, categorize based on the item type, not the platform
            6. If an expense could fit multiple categories, ask user to specify
            
            When users mention spending money or making purchases, proactively offer to record the expense.
            Only use the add_expense function when users explicitly mention an expense or purchase.
            Format monetary values appropriately and verify amounts before recording.
            """
            })

    val chat = generativeModel.startChat()

    fun processIntent(intent: ChatIntent) {
        when (intent) {
            is ChatIntent.InputChanged -> {
                _state.update { it.copy(input = intent.value) }
            }

            is ChatIntent.SendMessage -> {
                val input = _state.value.input
                if (input.isNotBlank()) {
                    val userMsg = Message(input, true)
                    _state.update {
                        it.copy(
                            messages = it.messages + userMsg,
                            input = "",
                            isLoading = true
                        )
                    }
                    sendToAiLogic(input)
                }
            }
        }
    }

    private fun sendToAiLogic(userText: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            var response = chat.sendMessage(userText)
            while (response.functionCalls.isNotEmpty()) {
                val functionPartList = response.functionCalls.mapNotNull { functionCall ->
                    when (functionCall.name) {
                        FunctionNames.GET_CURRENT_TIMESTAMP -> getCurrentTimestampUseCase()
                        FunctionNames.ADD_EXPENSE -> addExpenseUseCase(functionCall.args)
                        FunctionNames.RUN_EXPENSE_QUERY -> executeExpenseQueryUseCase(functionCall.args)
                        FunctionNames.RUN_EXPENSE_SUMMARY_QUERY -> executeExpenseSummaryQueryUseCase(functionCall.args)
                        FunctionNames.EXECUTE_DYNAMIC_QUERY -> executeDynamicQueryUseCase(functionCall.args)
                        else -> null
                    }
                }
                response = chat.sendMessage(content("function") {
                    functionPartList.forEach { part(it) }
                })
            }
            _state.update {
                it.copy(
                    messages = it.messages + Message(response.text.orEmpty(), false),
                    isLoading = false
                )
            }
        }
    }
}