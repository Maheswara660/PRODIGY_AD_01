package com.maheswara660.numerix

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun onNumberClick(digit: String) {
        _uiState.update { currentState ->
            val newExpr = if (currentState.isCalculated || currentState.errorMessage != null) {
                digit
            } else {
                currentState.expression + digit
            }
            val preview = calculatePreview(newExpr)
            currentState.copy(
                expression = newExpr,
                displayResult = preview,
                errorMessage = null,
                isCalculated = false
            )
        }
    }

    fun onOperatorClick(op: String) {
        _uiState.update { currentState ->
            if (currentState.errorMessage != null) {
                return@update currentState
            }
            val currentExpr = if (currentState.isCalculated) {
                currentState.displayResult
            } else {
                currentState.expression
            }

            if (currentExpr.isEmpty()) {
                if (op == "-") {
                    return@update currentState.copy(
                        expression = "-",
                        isCalculated = false,
                        errorMessage = null
                    )
                }
                return@update currentState
            }

            val lastChar = currentExpr.last()
            val newExpr = if (isOperatorChar(lastChar)) {
                // Replace trailing operator
                currentExpr.dropLast(1) + op
            } else {
                "$currentExpr $op "
            }

            currentState.copy(
                expression = newExpr,
                errorMessage = null,
                isCalculated = false
            )
        }
    }

    fun onDecimalClick() {
        _uiState.update { currentState ->
            val expr = if (currentState.isCalculated || currentState.errorMessage != null) {
                "0."
            } else {
                val lastToken = getLastNumberToken(currentState.expression)
                if (lastToken.contains(".")) {
                    return@update currentState // already has decimal
                }
                if (lastToken.isEmpty() || currentState.expression.endsWith(" ")) {
                    currentState.expression + "0."
                } else {
                    currentState.expression + "."
                }
            }

            val preview = calculatePreview(expr)
            currentState.copy(
                expression = expr,
                displayResult = preview,
                errorMessage = null,
                isCalculated = false
            )
        }
    }

    fun onClearClick() {
        _uiState.update { currentState ->
            currentState.copy(
                expression = "",
                displayResult = "0",
                errorMessage = null,
                isCalculated = false
            )
        }
    }

    fun onBackspaceClick() {
        _uiState.update { currentState ->
            if (currentState.isCalculated || currentState.errorMessage != null) {
                return@update currentState.copy(
                    expression = "",
                    displayResult = "0",
                    errorMessage = null,
                    isCalculated = false
                )
            }
            if (currentState.expression.isEmpty()) return@update currentState

            val newExpr = if (currentState.expression.endsWith(" ")) {
                currentState.expression.dropLast(3) // drop " op "
            } else {
                currentState.expression.dropLast(1)
            }

            val preview = calculatePreview(newExpr)
            currentState.copy(
                expression = newExpr,
                displayResult = if (preview.isEmpty()) "0" else preview,
                errorMessage = null
            )
        }
    }

    fun onToggleSignClick() {
        _uiState.update { currentState ->
            val targetExpr = if (currentState.isCalculated) currentState.displayResult else currentState.expression
            if (targetExpr.isEmpty() || targetExpr == "0") return@update currentState

            val tokens = tokenize(targetExpr)
            if (tokens.isEmpty()) return@update currentState

            val lastToken = tokens.last()
            if (isOperatorToken(lastToken)) return@update currentState

            val toggledToken = if (lastToken.startsWith("-")) {
                lastToken.substring(1)
            } else {
                "-$lastToken"
            }

            val newTokens = tokens.toMutableList()
            newTokens[newTokens.lastIndex] = toggledToken
            val newExpr = rebuildExpression(newTokens)
            val preview = calculatePreview(newExpr)

            currentState.copy(
                expression = newExpr,
                displayResult = preview,
                errorMessage = null,
                isCalculated = false
            )
        }
    }

    fun onPercentageClick() {
        _uiState.update { currentState ->
            val targetExpr = if (currentState.isCalculated) currentState.displayResult else currentState.expression
            if (targetExpr.isEmpty()) return@update currentState

            val tokens = tokenize(targetExpr)
            if (tokens.isEmpty()) return@update currentState

            val lastToken = tokens.last()
            if (isOperatorToken(lastToken)) return@update currentState

            val num = lastToken.toDoubleOrNull() ?: return@update currentState
            val percentVal = num / 100.0
            val formattedPercent = formatNumber(percentVal)

            val newTokens = tokens.toMutableList()
            newTokens[newTokens.lastIndex] = formattedPercent
            val newExpr = rebuildExpression(newTokens)
            val preview = calculatePreview(newExpr)

            currentState.copy(
                expression = newExpr,
                displayResult = preview,
                errorMessage = null,
                isCalculated = false
            )
        }
    }

    fun onCalculateClick() {
        _uiState.update { currentState ->
            if (currentState.expression.isEmpty()) return@update currentState

            try {
                val result = evaluateExpression(currentState.expression)
                val formattedResult = formatNumber(result)
                val historyItem = HistoryItem(
                    expression = currentState.expression,
                    result = formattedResult
                )
                val newHistory = listOf(historyItem) + currentState.history

                currentState.copy(
                    displayResult = formattedResult,
                    errorMessage = null,
                    isCalculated = true,
                    history = newHistory
                )
            } catch (e: ArithmeticException) {
                currentState.copy(
                    errorMessage = e.message ?: "Invalid operation",
                    isCalculated = false
                )
            } catch (e: Exception) {
                currentState.copy(
                    errorMessage = "Error",
                    isCalculated = false
                )
            }
        }
    }

    fun onSelectHistoryItem(item: HistoryItem) {
        _uiState.update { currentState ->
            currentState.copy(
                expression = item.result,
                displayResult = item.result,
                errorMessage = null,
                isCalculated = true
            )
        }
    }

    fun onClearHistoryClick() {
        _uiState.update { currentState ->
            currentState.copy(history = emptyList())
        }
    }

    private fun calculatePreview(expr: String): String {
        if (expr.isEmpty()) return "0"
        return try {
            val result = evaluateExpression(expr)
            formatNumber(result)
        } catch (e: Exception) {
            _uiState.value.displayResult
        }
    }

    private fun isOperatorChar(c: Char): Boolean {
        return c == '+' || c == '-' || c == '×' || c == '÷' || c == '*' || c == '/'
    }

    private fun isOperatorToken(token: String): Boolean {
        return token == "+" || token == "-" || token == "×" || token == "÷" || token == "*" || token == "/"
    }

    private fun getLastNumberToken(expr: String): String {
        val tokens = expr.split(" ")
        return tokens.lastOrNull { !isOperatorToken(it) } ?: ""
    }

    private fun tokenize(expr: String): List<String> {
        return expr.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
    }

    private fun rebuildExpression(tokens: List<String>): String {
        val sb = StringBuilder()
        for (i in tokens.indices) {
            val token = tokens[i]
            if (isOperatorToken(token)) {
                sb.append(" ").append(token).append(" ")
            } else {
                sb.append(token)
            }
        }
        return sb.toString().trim()
    }

    /**
     * Evaluates standard infix arithmetic expressions with precedence (+, -, ×/ *, ÷/ /)
     */
    fun evaluateExpression(expr: String): Double {
        val cleanExpr = expr.trim()
        if (cleanExpr.isEmpty()) return 0.0

        val rawTokens = cleanExpr.split("\\s+".toRegex()).filter { it.isNotEmpty() }
        if (rawTokens.isEmpty()) return 0.0

        // If the expression ends with an operator (e.g. "5 +"), evaluate the part up to the operator
        val tokens = if (isOperatorToken(rawTokens.last())) {
            rawTokens.dropLast(1)
        } else {
            rawTokens
        }
        if (tokens.isEmpty()) return 0.0

        // Pass 1: Multiplication and Division
        val values = mutableListOf<Double>()
        val ops = mutableListOf<String>()

        var i = 0
        while (i < tokens.size) {
            val token = tokens[i]
            if (isOperatorToken(token)) {
                ops.add(token)
            } else {
                val num = token.toDoubleOrNull()
                    ?: throw IllegalArgumentException("Invalid number: $token")
                values.add(num)
            }
            i++
        }

        if (values.isEmpty()) return 0.0

        // Process * and / (or × and ÷)
        val pass1Values = mutableListOf<Double>()
        val pass1Ops = mutableListOf<String>()

        pass1Values.add(values[0])
        var opIdx = 0
        while (opIdx < ops.size) {
            val op = ops[opIdx]
            val nextVal = values.getOrNull(opIdx + 1) ?: break

            if (op == "×" || op == "*") {
                val prev = pass1Values.removeAt(pass1Values.lastIndex)
                pass1Values.add(prev * nextVal)
            } else if (op == "÷" || op == "/") {
                if (nextVal == 0.0) {
                    throw ArithmeticException("Cannot divide by zero")
                }
                val prev = pass1Values.removeAt(pass1Values.lastIndex)
                pass1Values.add(prev / nextVal)
            } else {
                pass1Ops.add(op)
                pass1Values.add(nextVal)
            }
            opIdx++
        }

        // Pass 2: Addition and Subtraction
        var result = pass1Values[0]
        for (j in pass1Ops.indices) {
            val op = pass1Ops[j]
            val nextVal = pass1Values[j + 1]
            if (op == "+") {
                result += nextVal
            } else if (op == "-") {
                result -= nextVal
            }
        }

        if (result.isNaN() || result.isInfinite()) {
            throw ArithmeticException("Cannot divide by zero")
        }

        return result
    }

    private fun formatNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"

        // Format to maximum 8 decimal places and strip trailing zeros
        val bd = BigDecimal(value).setScale(8, RoundingMode.HALF_UP).stripTrailingZeros()
        val plain = bd.toPlainString()

        // If scientific notation is required for huge numbers
        if (plain.length > 12) {
            val df = DecimalFormat("0.######E0")
            return df.format(value)
        }

        return plain
    }
}
