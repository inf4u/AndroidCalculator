package com.example.calculator

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class HistoryItem(
    val id: Long,
    val expression: String,
    val result: String
)

data class CalculatorUiState(
    val expression: String = "",
    val previewResult: String = "",
    val errorType: ErrorType? = null,
    val isScientific: Boolean = false,
    val useDegrees: Boolean = true,
    val isDarkTheme: Boolean? = null,
    val justEvaluated: Boolean = false,
    val history: List<HistoryItem> = emptyList()
)

class CalculatorViewModel(
    private val engine: CalculatorEngine = CalculatorEngine()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private var nextHistoryId = 1L

    fun onDigit(digit: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val next = base + digit
            recalculate(state.copy(expression = next, justEvaluated = false, errorType = null))
        }
    }

    fun onDecimal() {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            val currentNumber = extractTrailingNumber(base)
            if (currentNumber.contains('.')) return@update state
            val prefix = if (currentNumber.isEmpty()) "0." else "."
            recalculate(state.copy(expression = base + prefix, justEvaluated = false, errorType = null))
        }
    }

    fun onOperator(operator: String) {
        _uiState.update { state ->
            val current = state.expression
            if (current.isEmpty()) {
                if (operator == "−") {
                    return@update state.copy(expression = "−", justEvaluated = false, errorType = null)
                }
                return@update state
            }

            val lastChar = current.last()
            val updated = when {
                isBinaryOperator(lastChar) -> {
                    if (operator == "−" && lastChar != '−' && lastChar != '+') {
                        current + operator
                    } else {
                        current.dropLast(1) + operator
                    }
                }
                lastChar == '(' && operator != "−" -> current
                else -> current + operator
            }

            recalculate(state.copy(expression = updated, justEvaluated = false, errorType = null))
        }
    }

    fun onPercent() {
        _uiState.update { state ->
            val current = state.expression
            if (current.isEmpty()) return@update state
            val last = current.last()
            if (last.isDigit() || last == ')' || last == 'π' || last == 'e') {
                recalculate(state.copy(expression = "$current%", justEvaluated = false, errorType = null))
            } else {
                state
            }
        }
    }

    fun onParenthesis() {
        _uiState.update { state ->
            val current = if (state.justEvaluated) "" else state.expression
            val openCount = current.count { it == '(' }
            val closeCount = current.count { it == ')' }
            val last = current.lastOrNull()

            val token = if (
                openCount > closeCount &&
                last != null &&
                (last.isDigit() || last == ')' || last == '%' || last == 'π' || last == 'e')
            ) {
                ")"
            } else {
                "("
            }

            recalculate(state.copy(expression = current + token, justEvaluated = false, errorType = null))
        }
    }

    fun onFunction(funcToken: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            recalculate(state.copy(expression = base + funcToken, justEvaluated = false, errorType = null))
        }
    }

    fun onConstant(constant: String) {
        _uiState.update { state ->
            val base = if (state.justEvaluated) "" else state.expression
            recalculate(state.copy(expression = base + constant, justEvaluated = false, errorType = null))
        }
    }

    fun onBackspace() {
        _uiState.update { state ->
            if (state.expression.isEmpty()) return@update state
            val trimmed = dropLastToken(state.expression)
            recalculate(state.copy(expression = trimmed, justEvaluated = false, errorType = null))
        }
    }

    fun onClear() {
        _uiState.update { state ->
            state.copy(
                expression = "",
                previewResult = "",
                errorType = null,
                justEvaluated = false
            )
        }
    }

    fun onEquals() {
        _uiState.update { state ->
            val expr = state.expression.trim()
            if (expr.isEmpty()) return@update state

            when (val result = engine.evaluate(expr, state.useDegrees, autoCloseParentheses = true)) {
                is EvaluationResult.Success -> {
                    val item = HistoryItem(
                        id = nextHistoryId++,
                        expression = expr,
                        result = result.formatted
                    )
                    val updatedHistory = if (state.history.firstOrNull()?.expression == expr &&
                        state.history.firstOrNull()?.result == result.formatted
                    ) {
                        state.history
                    } else {
                        listOf(item) + state.history.take(49)
                    }
                    state.copy(
                        expression = result.formatted,
                        previewResult = "",
                        errorType = null,
                        justEvaluated = true,
                        history = updatedHistory
                    )
                }
                is EvaluationResult.Error -> {
                    state.copy(errorType = result.type, previewResult = "")
                }
            }
        }
    }

    fun onToggleScientific() {
        _uiState.update { it.copy(isScientific = !it.isScientific) }
    }

    fun onToggleAngleUnit() {
        _uiState.update { state ->
            recalculate(state.copy(useDegrees = !state.useDegrees))
        }
    }

    fun onToggleTheme(currentlyDark: Boolean) {
        _uiState.update { it.copy(isDarkTheme = !currentlyDark) }
    }

    fun onSelectHistoryItem(value: String) {
        _uiState.update { state ->
            recalculate(state.copy(expression = value, justEvaluated = false, errorType = null))
        }
    }

    fun onClearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    private fun recalculate(state: CalculatorUiState): CalculatorUiState {
        val expr = state.expression
        if (expr.isEmpty() || isPureNumber(expr)) {
            return state.copy(previewResult = "")
        }
        return when (val result = engine.evaluate(expr, state.useDegrees, autoCloseParentheses = true)) {
            is EvaluationResult.Success -> state.copy(previewResult = result.formatted)
            is EvaluationResult.Error -> state.copy(previewResult = "")
        }
    }

    private fun isPureNumber(expr: String): Boolean =
        expr.matches(Regex("^[−-]?\\d*(\\.\\d*)?$"))

    private fun isBinaryOperator(ch: Char): Boolean =
        ch == '+' || ch == '−' || ch == '×' || ch == '÷' || ch == '^'

    private fun extractTrailingNumber(expr: String): String {
        val end = expr.length
        var start = end
        while (start > 0 && (expr[start - 1].isDigit() || expr[start - 1] == '.')) {
            start--
        }
        return expr.substring(start, end)
    }

    private fun dropLastToken(expr: String): String {
        val knownTokens = listOf("sin(", "cos(", "tan(", "log(", "ln(", "√(")
        for (token in knownTokens) {
            if (expr.endsWith(token)) {
                return expr.dropLast(token.length)
            }
        }
        return expr.dropLast(1)
    }
}
