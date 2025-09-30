package com.ponzylab.aiexpensemanager.ui.expenseList

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ponzylab.aiexpensemanager.data.Expense
import com.ponzylab.aiexpensemanager.ui.theme.AiExpenseManagerTheme
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ExpenseListScreen(
    expenseListViewModel: ExpenseListViewModel = hiltViewModel(),
    onBack: (() -> Unit)? = null
) {
    val state = expenseListViewModel.uiState.collectAsStateWithLifecycle()
    ExpenseListContent(state.value, onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseListContent(state: ExpenseListViewModel.UiState, onBack: (() -> Unit)? = null) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = "Expenses", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = { onBack?.invoke() }, enabled = onBack != null) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(it)) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                state.error != null -> {
                    Text(
                        text = state.error,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                state.expenses.isEmpty() -> {
                    Text(
                        text = "No expenses found.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(state.expenses) { expense ->
                            ExpenseCard(expense)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseCard(expense: Expense) {
    val categoryColor = categoryColorFor(expense.category)

    Card(
        modifier = Modifier
            .fillMaxWidth().padding(top = 2.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.note ?: "No note",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatPrettyDate(expense.date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formattedAmount(expense.amount),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                CategoryTag(
                    text = friendlyCategory(expense.category),
                    color = categoryColor
                )
            }
        }
    }
}

@Composable
private fun CategoryTag(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun formatPrettyDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

private fun formattedAmount(amount: Double): String {
    val abs = kotlin.math.abs(amount)
    val formatted = "%.2f".format(abs)
    return if (amount <= 0) "-$" + formatted else "$" + formatted
}

private fun categoryColorFor(category: String?): Color {
    val fallbackOnSurfaceVariant = Color(0xFF9E9E9E)
    val fallbackPrimary = Color(0xFF6750A4)
    val name = category?.trim()?.uppercase(Locale.getDefault()) ?: return fallbackOnSurfaceVariant
    return when (name) {
        "SHOPPING" -> Color(0xFF3D7BF6)
        "FOOD", "FOOD & DRINK", "FOOD_AND_DRINK" -> Color(0xFFFF8A00)
        "ENTERTAINMENT" -> Color(0xFFB06BF3)
        "TRANSPORT", "TRAVEL" -> Color(0xFF00B894)
        else -> fallbackPrimary
    }
}

private fun friendlyCategory(category: String?): String {
    val raw = category ?: return "Other"
    return when (raw.uppercase(Locale.getDefault())) {
        "FOOD_AND_DRINK" -> "Food & Drink"
        else -> raw.lowercase(Locale.getDefault()).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
    }
}

@Preview
@Composable
private fun ExpenseListPreview() {
    AiExpenseManagerTheme {
        ExpenseListContent(
            state = ExpenseListViewModel.UiState(
                isLoading = false,
                error = null,
                expenses = listOf(
                    Expense(note = "Groceries", amount = -25.0, category = "SHOPPING", date = 1721452800000),
                    Expense(note = "Coffee Shop", amount = -15.0, category = "FOOD_AND_DRINK", date = 1721348400000),
                    Expense(note = "Taxi Ride", amount = -50.0, category = "TRANSPORT", date = 1721262000000)
                )
            )
        )
    }
}