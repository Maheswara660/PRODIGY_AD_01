package com.maheswara660.numerix

data class HistoryItem(
    val id: Long = System.currentTimeMillis(),
    val expression: String,
    val result: String
)

data class CalculatorUiState(
    val expression: String = "",
    val displayResult: String = "0",
    val errorMessage: String? = null,
    val history: List<HistoryItem> = emptyList(),
    val isCalculated: Boolean = false
)
