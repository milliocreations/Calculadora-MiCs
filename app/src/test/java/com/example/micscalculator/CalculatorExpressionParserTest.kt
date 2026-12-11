package com.milliocreations.micscalculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorExpressionParserTest {
    @Test
    fun respectsPrecedenceAndParentheses() {
        assertEquals(14.0, CalculatorExpressionParser("2+3×4").parse(), 0.0)
        assertEquals(20.0, CalculatorExpressionParser("(2+3)×4").parse(), 0.0)
    }

    @Test
    fun supportsDecimalCommaPowerAndMod() {
        assertEquals(3.0, CalculatorExpressionParser("1,5×2").parse(), 0.0)
        assertEquals(512.0, CalculatorExpressionParser("2^3^2").parse(), 0.0)
        assertEquals(1.0, CalculatorExpressionParser("10mod3").parse(), 0.0)
    }

    @Test
    fun divisionByZeroIsNaN() {
        assertTrue(CalculatorExpressionParser("1÷0").parse().isNaN())
    }

    @Test(expected = IllegalArgumentException::class)
    fun incompleteExpressionFails() {
        CalculatorExpressionParser("(2+3").parse()
    }
}
