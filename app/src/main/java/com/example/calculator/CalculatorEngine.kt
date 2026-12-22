package com.example.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

sealed class EvaluationResult {
    data class Success(val formatted: String, val value: Double) : EvaluationResult()
    data class Error(val type: ErrorType) : EvaluationResult()
}

enum class ErrorType {
    DIVISION_BY_ZERO,
    INVALID_EXPRESSION,
    MATH_ERROR
}

class CalculatorEngine {

    fun evaluate(
        rawExpression: String,
        useDegrees: Boolean = true,
        autoCloseParentheses: Boolean = false
    ): EvaluationResult {
        val cleaned = normalize(rawExpression, autoCloseParentheses)
        if (cleaned.isEmpty()) {
            return EvaluationResult.Error(ErrorType.INVALID_EXPRESSION)
        }

        return try {
            val parser = ExpressionParser(cleaned, useDegrees)
            val result = parser.parse()
            if (result.isNaN() || result.isInfinite()) {
                EvaluationResult.Error(ErrorType.MATH_ERROR)
            } else {
                EvaluationResult.Success(formatResult(result), result)
            }
        } catch (_: DivideByZeroException) {
            EvaluationResult.Error(ErrorType.DIVISION_BY_ZERO)
        } catch (_: MathDomainException) {
            EvaluationResult.Error(ErrorType.MATH_ERROR)
        } catch (_: IllegalArgumentException) {
            EvaluationResult.Error(ErrorType.INVALID_EXPRESSION)
        }
    }

    private fun normalize(input: String, autoCloseParentheses: Boolean): String {
        val sb = StringBuilder()
        var openCount = 0
        for (ch in input) {
            when (ch) {
                ' ', '\u00A0', ',' -> continue
                '×', '·', '✕' -> sb.append('*')
                '÷' -> sb.append('/')
                '−', '–' -> sb.append('-')
                '√' -> sb.append("sqrt")
                '(' -> {
                    openCount++
                    sb.append('(')
                }
                ')' -> {
                    if (openCount > 0) {
                        openCount--
                        sb.append(')')
                    } else {
                        sb.append(')')
                    }
                }
                else -> sb.append(ch)
            }
        }

        if (autoCloseParentheses && openCount > 0) {
            repeat(openCount) { sb.append(')') }
        }
        return sb.toString()
    }

    fun formatResult(value: Double): String {
        if (abs(value) < 1e-12) return "0"

        val absValue = abs(value)
        if (absValue >= 1e12 || (absValue > 0 && absValue < 1e-9)) {
            val rounded = BigDecimal(value, MathContext(10, RoundingMode.HALF_UP))
                .stripTrailingZeros()
            return rounded.toString().replace("E+", "E")
        }

        val bd = BigDecimal.valueOf(value)
            .round(MathContext(12, RoundingMode.HALF_UP))
            .setScale(10, RoundingMode.HALF_UP)
            .stripTrailingZeros()

        val plain = bd.toPlainString()
        return if (plain == "-0") "0" else plain
    }

    private class DivideByZeroException : RuntimeException()
    private class MathDomainException : RuntimeException()

    private class ExpressionParser(
        private val input: String,
        private val useDegrees: Boolean
    ) {
        private var pos = 0

        fun parse(): Double {
            val value = parseExpression()
            if (pos != input.length) {
                throw IllegalArgumentException("Unexpected trailing character at index $pos")
            }
            return value
        }

        private fun peek(): Char? = if (pos < input.length) input[pos] else null

        private fun eat(expected: Char): Boolean {
            if (peek() == expected) {
                pos++
                return true
            }
            return false
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                x = when {
                    eat('+') -> x + parseTerm()
                    eat('-') -> x - parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                x = when {
                    eat('*') -> x * parseFactor()
                    eat('/') -> {
                        val divisor = parseFactor()
                        if (abs(divisor) == 0.0) throw DivideByZeroException()
                        x / divisor
                    }
                    startsImplicitMultiplication() -> x * parseFactor()
                    else -> return x
                }
            }
        }

        private fun startsImplicitMultiplication(): Boolean {
            val ch = peek() ?: return false
            return ch == '(' || ch == 'π' || ch.isLetter()
        }

        private fun parseFactor(): Double {
            if (eat('+')) return parseFactor()
            if (eat('-')) return -parseFactor()

            var x = parsePostfix()
            if (eat('^')) {
                val exponent = parseFactor() // right-associative
                x = x.pow(exponent)
                if (x.isNaN() || x.isInfinite()) throw MathDomainException()
            }
            return x
        }

        private fun parsePostfix(): Double {
            var x = parsePrimary()
            while (eat('%')) {
                x /= 100.0
            }
            return x
        }

        private fun parsePrimary(): Double {
            val ch = peek() ?: throw IllegalArgumentException("Unexpected end of expression")

            if (eat('(')) {
                val value = parseExpression()
                if (!eat(')')) {
                    throw IllegalArgumentException("Missing closing parenthesis")
                }
                return value
            }

            if (ch == 'π') {
                pos++
                return Math.PI
            }

            if (ch.isDigit() || ch == '.') {
                val start = pos
                var dotCount = 0
                while (peek()?.let { it.isDigit() || it == '.' } == true) {
                    if (peek() == '.') {
                        dotCount++
                        if (dotCount > 1) throw IllegalArgumentException("Multiple decimals")
                    }
                    pos++
                }
                val numStr = input.substring(start, pos)
                if (numStr == ".") throw IllegalArgumentException("Lone decimal point")
                return numStr.toDouble()
            }

            if (ch.isLetter()) {
                val start = pos
                while (peek()?.isLetter() == true) {
                    pos++
                }
                val name = input.substring(start, pos).lowercase()
                if (name == "e") return Math.E
                if (name == "pi") return Math.PI

                val arg = parsePrimary()
                return applyFunction(name, arg)
            }

            throw IllegalArgumentException("Unexpected character: $ch")
        }

        private fun applyFunction(name: String, arg: Double): Double {
            val angle = if (useDegrees) Math.toRadians(arg) else arg
            return when (name) {
                "sin" -> cleanTrig(sin(angle))
                "cos" -> cleanTrig(cos(angle))
                "tan" -> {
                    val c = cos(angle)
                    if (abs(c) < 1e-12) throw MathDomainException()
                    cleanTrig(sin(angle) / c)
                }
                "sqrt" -> {
                    if (arg < 0.0) throw MathDomainException()
                    sqrt(arg)
                }
                "ln" -> {
                    if (arg <= 0.0) throw MathDomainException()
                    ln(arg)
                }
                "log" -> {
                    if (arg <= 0.0) throw MathDomainException()
                    log10(arg)
                }
                else -> throw IllegalArgumentException("Unknown function: $name")
            }
        }

        private fun cleanTrig(value: Double): Double = if (abs(value) < 1e-12) 0.0 else value
    }
}
