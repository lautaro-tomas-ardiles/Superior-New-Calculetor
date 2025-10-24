package com.example.new_calculetor.calculator

import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

class Calculator {
    private var positionEnInput = -1
    private var characterActual = ' '
    private lateinit var expressionGeneral: String

    private fun nextChar() {
        positionEnInput++
        characterActual =
            if (positionEnInput < expressionGeneral.length) expressionGeneral[positionEnInput] else '\u0000'
    }

    private fun eat(expected: Char): Boolean {
        while (characterActual == ' ') nextChar()
        if (characterActual == expected) {
            nextChar()
            return true
        } else {
            return false
        }
    }

    private fun parseExpression(): Float {
        var result = parseTerm()
        while (true) {
            result = when {
                eat('+') -> result + parseTerm()
                eat('-') -> result - parseTerm()
                else -> return result
            }
        }
    }

    private fun parseTerm(): Float {
        var result = parseFactor()
        while (true) {
            result = when {
                eat('*') -> result * parseFactor()
                eat('/') -> result / parseFactor()
                else -> return result
            }
        }
    }

    private fun parseFactor(): Float {
        if (eat('+')) return parseFactor()
        if (eat('-')) return -parseFactor()

        val startPos = positionEnInput
        var result: Float

        when {
            eat('(') -> {
                result = parseExpression()
                if (!eat(')')) throw RuntimeException("Missing closing parenthesis")
            }

            characterActual.isDigit() || characterActual == '.' -> {
                while (characterActual.isDigit() || characterActual == '.') nextChar()
                val numberStr = expressionGeneral.substring(startPos, positionEnInput)
                result = numberStr.toFloat()
            }

            characterActual.isLetter() -> {
                while (characterActual.isLetter()) nextChar()
                val func = expressionGeneral.substring(startPos, positionEnInput)
                val arg = parseFactor()
                result = when (func) {
                    "sin" -> sin(Math.toRadians(arg.toDouble()).toFloat())
                    "cos" -> cos(Math.toRadians(arg.toDouble()).toFloat())
                    "sqrt" -> sqrt(arg)
                    "tan" -> tan(Math.toRadians(arg.toDouble()).toFloat())
                    else -> throw RuntimeException("Unknown function: $func")
                }
            }

            else -> throw RuntimeException("Unexpected character: $characterActual at pos $positionEnInput")
        }

        if (eat('^')) {
            result = result.pow(parseFactor())
        }

        return result
    }

    fun resolve(expression: String): Float {
        expressionGeneral = expression
        positionEnInput = -1
        characterActual = ' '
        nextChar()
        val result = parseExpression()
        if (positionEnInput < expressionGeneral.length)
            throw RuntimeException("Unexpected character: $characterActual at pos $positionEnInput")
        return result
    }
}