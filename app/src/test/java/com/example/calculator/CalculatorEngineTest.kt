package com.example.calculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorEngineTest {

    private val engine = CalculatorEngine()

    private fun assertEvaluatesTo(expected: String, expression: String, useDegrees: Boolean = true) {
        val result = engine.evaluate(expression, useDegrees = useDegrees, autoCloseParentheses = true)
        assertTrue("Expected success for '$expression' but got $result", result is EvaluationResult.Success)
        assertEquals(expected, (result as EvaluationResult.Success).formatted)
    }

    private fun assertError(expected: ErrorType, expression: String, useDegrees: Boolean = true) {
        val result = engine.evaluate(expression, useDegrees = useDegrees)
        assertTrue("Expected error $expected for '$expression' but got $result", result is EvaluationResult.Error)
        assertEquals(expected, (result as EvaluationResult.Error).type)
    }

    @Test
    fun basicArithmeticAndPrecedence() {
        assertEvaluatesTo("5", "2+3")
        assertEvaluatesTo("14", "2+3×4")
        assertEvaluatesTo("20", "(2+3)×4")
        assertEvaluatesTo("4.5", "9÷2")
        assertEvaluatesTo("7", "10−3")
        assertEvaluatesTo("0.3", "0.1+0.2")
    }

    @Test
    fun unaryMinusAndPowers() {
        assertEvaluatesTo("-5", "−5")
        assertEvaluatesTo("8", "2^3")
        assertEvaluatesTo("512", "2^3^2")
        assertEvaluatesTo("0.25", "2^−2")
        assertEvaluatesTo("-9", "−3^2")
    }

    @Test
    fun percentageAndImplicitMultiplication() {
        assertEvaluatesTo("0.5", "50%")
        assertEvaluatesTo("20", "200×10%")
        assertEvaluatesTo("14", "2(3+4)")
        assertEvaluatesTo("6", "2√(9)")
    }

    @Test
    fun scientificFunctionsAndConstants() {
        assertEvaluatesTo("0.5", "sin(30)", useDegrees = true)
        assertEvaluatesTo("0", "cos(90)", useDegrees = true)
        assertEvaluatesTo("1", "tan(45)", useDegrees = true)
        assertEvaluatesTo("1", "sin(π÷2)", useDegrees = false)
        assertEvaluatesTo("5", "√(25)")
        assertEvaluatesTo("2", "log(100)")
        assertEvaluatesTo("1", "ln(e)")
    }

    @Test
    fun autoClosesParenthesesAndHandlesErrors() {
        assertEvaluatesTo("14", "2(3+4")
        assertError(ErrorType.DIVISION_BY_ZERO, "8÷0")
        assertError(ErrorType.MATH_ERROR, "√(−4)")
        assertError(ErrorType.MATH_ERROR, "log(0)")
        assertError(ErrorType.MATH_ERROR, "tan(90)", useDegrees = true)
        assertError(ErrorType.INVALID_EXPRESSION, "2++")
        assertError(ErrorType.INVALID_EXPRESSION, "")
    }
}
