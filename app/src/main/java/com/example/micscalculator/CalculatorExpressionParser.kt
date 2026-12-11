package com.milliocreations.micscalculator

import kotlin.math.pow

// Lee una operación escrita, por ejemplo "(2+3)×4", y devuelve el resultado.
// Respeta los paréntesis y el orden normal de las operaciones.
internal class CalculatorExpressionParser(private val source: String) {
    private var position = 0

    // Empieza el cálculo y comprueba que no sobre ningún símbolo al final.
    fun parse(): Double {
        val result = parseSum()
        skipSpaces()
        require(position == source.length) { "Expresión incompleta" }
        return result
    }

    // Sumas y restas.
    private fun parseSum(): Double {
        var value = parseProduct()
        while (true) {
            skipSpaces()
            value = when {
                take('+') -> value + parseProduct()
                take('-') || take('−') -> value - parseProduct()
                else -> return value
            }
        }
    }

    // Multiplicaciones, divisiones y resto (mod). Van antes que sumas y restas.
    private fun parseProduct(): Double {
        var value = parsePower()
        while (true) {
            skipSpaces()
            value = when {
                take('×') || take('*') -> value * parsePower()
                take('÷') || take('/') -> {
                    val divisor = parsePower()
                    if (divisor == 0.0) Double.NaN else value / divisor
                }
                source.startsWith("mod", position, ignoreCase = true) -> {
                    position += 3
                    val divisor = parsePower()
                    if (divisor == 0.0) Double.NaN else value % divisor
                }
                else -> return value
            }
        }
    }

    // Potencias, por ejemplo 2^3.
    private fun parsePower(): Double {
        val base = parseUnary()
        skipSpaces()
        return if (take('^')) base.pow(parsePower()) else base
    }

    // Números negativos y paréntesis.
    private fun parseUnary(): Double {
        skipSpaces()
        return when {
            take('+') -> parseUnary()
            take('-') || take('−') -> -parseUnary()
            take('(') -> {
                val value = parseSum()
                skipSpaces()
                require(take(')')) { "Falta cerrar un paréntesis" }
                value
            }
            else -> parseNumber()
        }
    }

    // Lee un número, aceptando coma o punto para los decimales.
    private fun parseNumber(): Double {
        skipSpaces()
        val start = position
        var decimalSeen = false
        while (position < source.length) {
            val char = source[position]
            when {
                char.isDigit() -> position++
                (char == ',' || char == '.') && !decimalSeen -> { decimalSeen = true; position++ }
                else -> break
            }
        }
        require(position > start) { "Falta un número" }
        return source.substring(start, position).replace(',', '.').toDouble()
    }

    // Mira si el siguiente símbolo es el esperado y, si lo es, avanza.
    private fun take(char: Char): Boolean {
        if (position < source.length && source[position] == char) {
            position++
            return true
        }
        return false
    }

    // Salta los espacios en blanco de la operación.
    private fun skipSpaces() {
        while (position < source.length && source[position].isWhitespace()) position++
    }
}
