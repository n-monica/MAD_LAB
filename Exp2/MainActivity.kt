
package com.example.calculator

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.*

class MainActivity : AppCompatActivity() {

    private lateinit var display: EditText
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        display = findViewById(R.id.display)
        result = findViewById(R.id.result)

        display.showSoftInputOnFocus = false

        setupNumberButtons()
        setupOperatorButtons()
        setupScientificButtons()
        setupOtherButtons()
    }

    private fun setupNumberButtons() {
        val numberIds = intArrayOf(
            R.id.btn0, R.id.btn1, R.id.btn2,
            R.id.btn3, R.id.btn4, R.id.btn5,
            R.id.btn6, R.id.btn7, R.id.btn8,
            R.id.btn9
        )

        for (id in numberIds) {
            findViewById<Button>(id).setOnClickListener {
                display.append((it as Button).text)
            }
        }
    }

    private fun setupOperatorButtons() {
        val operators = mapOf(
            R.id.btnPlus to "+",
            R.id.btnMinus to "-",
            R.id.btnMultiply to "*",
            R.id.btnDivide to "/",
            R.id.btnMod to "%",
            R.id.btnPow to "^"
        )

        for ((id, symbol) in operators) {
            findViewById<Button>(id).setOnClickListener {
                display.append(symbol)
            }
        }
    }

    private fun setupScientificButtons() {
        val functions = mapOf(
            R.id.btnSin to "sin(",
            R.id.btnCos to "cos(",
            R.id.btnTan to "tan(",
            R.id.btnSqrt to "sqrt(",
            R.id.btnLog to "log(",
            R.id.btnLn to "ln("
        )

        for ((id, function) in functions) {
            findViewById<Button>(id).setOnClickListener {
                display.append(function)
            }
        }
    }

    private fun setupOtherButtons() {

        findViewById<Button>(R.id.btnDot).setOnClickListener {
            display.append(".")
        }

        findViewById<Button>(R.id.btnClear).setOnClickListener {
            display.text.clear()
            result.text = "= 0"
        }

        findViewById<Button>(R.id.btnEquals).setOnClickListener {
            try {
                val expression = display.text.toString()
                val answer = ExpressionParser(expression).parse()

                if (!answer.isFinite()) {
                    throw ArithmeticException("Invalid result")
                }

                result.text = "= ${formatResult(answer)}"
            } catch (e: Exception) {
                result.text = "Error"
            }
        }
    }

    private fun formatResult(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            "%.8f".format(value).trimEnd('0').trimEnd('.')
        }
    }

    private class ExpressionParser(private val input: String) {

        private var position = 0

        fun parse(): Double {
            val value = parseExpression()
            skipSpaces()

            if (position != input.length) {
                throw IllegalArgumentException("Invalid expression")
            }

            return value
        }

        private fun parseExpression(): Double {
            var value = parseTerm()

            while (true) {
                skipSpaces()

                when {
                    match('+') -> value += parseTerm()
                    match('-') -> value -= parseTerm()
                    else -> return value
                }
            }
        }

        private fun parseTerm(): Double {
            var value = parsePower()

            while (true) {
                skipSpaces()

                when {
                    match('*') -> value *= parsePower()
                    match('/') -> {
                        val divisor = parsePower()
                        if (divisor == 0.0) {
                            throw ArithmeticException("Division by zero")
                        }
                        value /= divisor
                    }
                    match('%') -> {
                        val divisor = parsePower()
                        if (divisor == 0.0) {
                            throw ArithmeticException("Division by zero")
                        }
                        value %= divisor
                    }
                    else -> return value
                }
            }
        }

        private fun parsePower(): Double {
            var value = parseUnary()

            skipSpaces()

            if (match('^')) {
                value = value.pow(parsePower())
            }

            return value
        }

        private fun parseUnary(): Double {
            skipSpaces()

            if (match('-')) return -parseUnary()
            if (match('+')) return parseUnary()

            return parsePrimary()
        }

        private fun parsePrimary(): Double {
            skipSpaces()

            if (match('(')) {
                val value = parseExpression()

                if (!match(')')) {
                    throw IllegalArgumentException("Missing )")
                }

                return value
            }

            if (position < input.length && input[position].isLetter()) {
                val name = readName()

                if (!match('(')) {
                    throw IllegalArgumentException("Missing (")
                }

                val argument = parseExpression()

                if (!match(')')) {
                    throw IllegalArgumentException("Missing )")
                }

                return when (name) {
                    "sin" -> sin(Math.toRadians(argument))
                    "cos" -> cos(Math.toRadians(argument))
                    "tan" -> tan(Math.toRadians(argument))
                    "sqrt" -> sqrt(argument)
                    "log" -> log10(argument)
                    "ln" -> ln(argument)
                    else -> throw IllegalArgumentException("Unknown function")
                }
            }

            return parseNumber()
        }

        private fun parseNumber(): Double {
            skipSpaces()

            val start = position

            while (position < input.length &&
                (input[position].isDigit() || input[position] == '.')) {
                position++
            }

            if (start == position) {
                throw IllegalArgumentException("Number expected")
            }

            return input.substring(start, position).toDouble()
        }

        private fun readName(): String {
            val start = position

            while (position < input.length && input[position].isLetter()) {
                position++
            }

            return input.substring(start, position)
        }

        private fun match(char: Char): Boolean {
            if (position < input.length && input[position] == char) {
                position++
                return true
            }

            return false
        }

        private fun skipSpaces() {
            while (position < input.length && input[position].isWhitespace()) {
                position++
            }
        }
    }
}
