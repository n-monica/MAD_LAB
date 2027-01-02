
package com.example.calculator

import kotlin.math.*

class CalculatorEngine {

    private var currentValue = 0.0
    private var storedValue = 0.0
    private var pendingOperator: String? = null
    private var newNumber = true

    fun inputDigit(digit: String) {
        if (newNumber) {
            currentValue = digit.toDouble()
            newNumber = false
        } else {
            currentValue = (currentValue.toString() + digit).toDouble()
        }
    }

    fun inputDecimal() {
        if (newNumber) {
            currentValue = 0.0
            newNumber = false
        }
    }

    fun setOperator(operator: String) {
        storedValue = currentValue
        pendingOperator = operator
        newNumber = true
    }

    fun calculate(): Double {
        val result = when (pendingOperator) {
            "+" -> storedValue + currentValue
            "-" -> storedValue - currentValue
            "*" -> storedValue * currentValue
            "/" -> {
                if (currentValue == 0.0) {
                    throw ArithmeticException("Cannot divide by zero")
                }
                storedValue / currentValue
            }
            else -> currentValue
        }

        currentValue = result
        pendingOperator = null
        newNumber = true

        return result
    }

    fun sin(): Double {
        currentValue = kotlin.math.sin(Math.toRadians(currentValue))
        newNumber = true
        return currentValue
    }

    fun cos(): Double {
        currentValue = kotlin.math.cos(Math.toRadians(currentValue))
        newNumber = true
        return currentValue
    }

    fun tan(): Double {
        currentValue = kotlin.math.tan(Math.toRadians(currentValue))
        newNumber = true
        return currentValue
    }

    fun sqrt(): Double {
        if (currentValue < 0) {
            throw ArithmeticException("Invalid square root")
        }
        currentValue = kotlin.math.sqrt(currentValue)
        newNumber = true
        return currentValue
    }

    fun log(): Double {
        if (currentValue <= 0) {
            throw ArithmeticException("Invalid logarithm")
        }
        currentValue = kotlin.math.log10(currentValue)
        newNumber = true
        return currentValue
    }

    fun ln(): Double {
        if (currentValue <= 0) {
            throw ArithmeticException("Invalid natural logarithm")
        }
        currentValue = kotlin.math.ln(currentValue)
        newNumber = true
        return currentValue
    }

    fun power(exponent: Double): Double {
        currentValue = currentValue.pow(exponent)
        newNumber = true
        return currentValue
    }

    fun mod(value: Double): Double {
        if (value == 0.0) {
            throw ArithmeticException("Cannot divide by zero")
        }
        currentValue %= value
        newNumber = true
        return currentValue
    }

    fun clear() {
        currentValue = 0.0
        storedValue = 0.0
        pendingOperator = null
        newNumber = true
    }

    fun getCurrentValue(): Double {
        return currentValue
    }
}
