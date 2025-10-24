package com.example.new_calculetor.calculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class CalculatorViewModel: ViewModel() {
    private var _expressionForUI by mutableStateOf("")
    val expressionForUI: String
        get() = _expressionForUI

    private var _expressionForCalculate by mutableStateOf("")

    private var _result by mutableFloatStateOf(0.0f)
    val result: Float
        get() = _result

    fun appendToExpression(value: String) {
        if (_expressionForUI.contains("Error")) {
            _expressionForUI = ""
            _expressionForCalculate = ""
        }
        _expressionForUI += when (value) {
            "÷" -> " ÷ "
            "×" -> " × "
            "-" -> " - "
            "+" -> " + "
            "^" -> " ^ "
            "√" -> " √("
            "sin" -> " sin("
            "cos" -> " cos("
            "tan" -> " tan("
            else -> value
        }
    }

    fun appendToExpressionCalculate(value: String) {
        _expressionForCalculate += when (value) {
            "×" -> "*"
            "÷" -> "/"
            "ans" -> "${this._result}"
            "√" -> "sqrt("
            "sin" -> "sin("
            "cos" -> "cos("
            "tan" -> "tan("
            "π" -> "${Math.PI}"
            "e" -> "${Math.E}"
            else -> value
        }
    }

    fun deleteAll() {
        _expressionForUI = ""
        _expressionForCalculate = ""
        _result = 0.0f
    }

    fun deleteLast() {
        if (_expressionForUI.isEmpty()) return

        when {
            _expressionForUI.contains("Error") -> {
                _expressionForUI = ""
                _expressionForCalculate = ""
                _result = 0.0f
            }
            /**
             * se comprueba si la longitud de la expresion es mayor o igual a 3
             * (por los espacion el tamaño minimo es de 3), y si el anteultimo caracter es un operador
             * (el anteultimo por que el ultimo seria un espacio)
             */
            _expressionForUI.length >= 3 &&
                    _expressionForUI[_expressionForUI.length - 2] in listOf('+', '-', '÷', '×', '√', '^') -> {
                _expressionForUI = _expressionForUI.dropLast(3)
                _expressionForCalculate = _expressionForCalculate.dropLast(3)
            }

            _expressionForUI.endsWith("ans") -> {
                _expressionForUI = _expressionForUI.dropLast(3)
                _expressionForCalculate = _expressionForCalculate.dropLast(3)
            }

            _expressionForUI.endsWith("cos(") ||
                _expressionForUI.endsWith("sin(") ||
                     _expressionForUI.endsWith("tan(") -> {
                _expressionForUI = _expressionForUI.dropLast(4)
                _expressionForCalculate = _expressionForCalculate.dropLast(4)
            }

            else -> {
                _expressionForUI = _expressionForUI.dropLast(1)
                _expressionForCalculate = _expressionForCalculate.dropLast(1)
            }
        }
    }

    fun calculate() {
        try {
            _result = Calculator().resolve(_expressionForCalculate)
            _expressionForCalculate = ""
            _expressionForUI = ""
        } catch (e: Exception) {
            _expressionForUI = "Error: ${e.message}"
            _expressionForCalculate = ""
            _result = 0.0f
        }
    }

}