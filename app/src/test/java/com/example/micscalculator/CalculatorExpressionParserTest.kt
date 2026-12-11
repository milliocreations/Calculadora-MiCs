package com.milliocreations.micscalculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Comprobaciones automáticas del cálculo. Si algo se rompe, estas pruebas avisan.
class CalculatorExpressionParserTest {
    @Test
    // Comprueba el orden de operaciones y los paréntesis.
    fun respectsPrecedenceAndParentheses() {
        assertEquals(14.0, CalculatorExpressionParser("2+3×4").parse(), 0.0)
        assertEquals(20.0, CalculatorExpressionParser("(2+3)×4").parse(), 0.0)
    }

    @Test
    // Comprueba decimales con coma, potencias y resto de una división.
    fun supportsDecimalCommaPowerAndMod() {
        assertEquals(3.0, CalculatorExpressionParser("1,5×2").parse(), 0.0)
        assertEquals(512.0, CalculatorExpressionParser("2^3^2").parse(), 0.0)
        assertEquals(1.0, CalculatorExpressionParser("10mod3").parse(), 0.0)
    }

    @Test
    // Dividir entre cero debe dar error, no un número inventado.
    fun divisionByZeroIsNaN() {
        assertTrue(CalculatorExpressionParser("1÷0").parse().isNaN())
    }

    @Test(expected = IllegalArgumentException::class)
    // Una operación sin cerrar el paréntesis debe dar error.
    fun incompleteExpressionFails() {
        CalculatorExpressionParser("(2+3").parse()
    }
}
