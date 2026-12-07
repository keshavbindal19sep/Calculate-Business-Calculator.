package com.keshav.calculatebusiness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Screen = Color(0xFF101114)
private val NumberKey = Color(0xFF303136)
private val FunctionKey = Color(0xFF5A5B60)
private val OperatorKey = Color(0xFFFF9F0A)
private val MainText = Color(0xFFFFFFFF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(16, 17, 20)
        window.navigationBarColor = android.graphics.Color.rgb(16, 17, 20)
        setContent { MaterialTheme { CalculateApp() } }
    }
}

@Composable
private fun CalculateApp() {
    var expression by remember { mutableStateOf("0") }
    var result by remember { mutableStateOf("") }
    var justCalculated by remember { mutableStateOf(false) }

    fun press(key: String) {
        when (key) {
            "AC" -> {
                expression = "0"
                result = ""
                justCalculated = false
            }
            "DEL" -> {
                expression = if (expression.length <= 1) "0" else expression.dropLast(1)
                if (expression == "-") expression = "0"
                result = ""
                justCalculated = false
            }
            "=" -> {
                try {
                    val value = CalculatorParser(expression).parse()
                    expression = formatNumber(value)
                    result = ""
                    justCalculated = true
                } catch (_: Exception) {
                    result = "Error"
                    justCalculated = false
                }
            }
            "+/-" -> {
                if (justCalculated) justCalculated = false
                expression = toggleLastNumberSign(expression)
                result = ""
            }
            else -> {
                val operators = listOf("+", "-", "*", "/")
                if (key in operators) {
                    if (justCalculated) justCalculated = false
                    if (expression == "0" && key != "-") return
                    expression = if (expression.last().toString() in operators) {
                        expression.dropLast(1) + key
                    } else expression + key
                } else if (key == "%") {
                    if (expression.last().isDigit()) expression += "%"
                } else if (key == ".") {
                    if (justCalculated) {
                        expression = "0."
                        justCalculated = false
                    } else {
                        val currentNumber = expression.substring((expression.indexOfLast { it in "+-*/" } + 1).coerceAtLeast(0))
                        if (!currentNumber.contains(".")) {
                            expression += if (expression.last().isDigit()) "." else "0."
                        }
                    }
                } else {
                    if (justCalculated) {
                        expression = key
                        justCalculated = false
                    } else {
                        expression = if (expression == "0") key else expression + key
                    }
                }
                result = ""
            }
        }
    }

    val keys = listOf(
        listOf("AC", "+/-", "%", "/"),
        listOf("7", "8", "9", "*"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("DEL", "0", ".", "=")
    )

    Surface(modifier = Modifier.fillMaxSize(), color = Screen) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Calculator",
                color = Color(0xFFB8B8BC),
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 8.dp, top = 8.dp)
            )
            Column(
                modifier = Modifier.weight(1.5f).fillMaxWidth().padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = expression.replace("*", "×").replace("/", "÷"),
                    color = MainText,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (result.isNotEmpty()) {
                    Text(
                        text = result,
                        color = Color(0xFFB8B8BC),
                        fontSize = 25.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(4f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                keys.forEach { row ->
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        row.forEach { key ->
                            val isOperator = key in listOf("/", "*", "-", "+", "=")
                            val isFunction = key in listOf("AC", "+/-", "%", "DEL")
                            Button(
                                onClick = { press(key) },
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        isOperator -> OperatorKey
                                        isFunction -> FunctionKey
                                        else -> NumberKey
                                    },
                                    contentColor = MainText
                                ),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = when (key) {
                                        "*" -> "×"
                                        "/" -> "÷"
                                        else -> key
                                    },
                                    fontSize = if (key.length > 2) 17.sp else 25.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun toggleLastNumberSign(input: String): String {
    if (input.isEmpty() || input == "0") return "-0"
    var start = input.length - 1
    while (start >= 0 && (input[start].isDigit() || input[start] == '.')) start--
    val numberStart = start + 1
    if (numberStart >= input.length) return input
    val hasUnaryMinus = start >= 0 && input[start] == '-' &&
        (start == 0 || input[start - 1] in "+-*/")
    return if (hasUnaryMinus) {
        input.removeRange(start, start + 1)
    } else {
        input.substring(0, numberStart) + "-" + input.substring(numberStart)
    }
}

private fun formatNumber(value: Double): String {
    if (!value.isFinite()) throw ArithmeticException("Invalid result")
    if (value == 0.0) return "0"
    return if (value % 1.0 == 0.0 && value >= Long.MIN_VALUE.toDouble() && value <= Long.MAX_VALUE.toDouble()) {
        value.toLong().toString()
    } else {
        String.format(Locale.US, "%.8f", value).trimEnd('0').trimEnd('.')
    }
}

private class CalculatorParser(private val input: String) {
    private var position = 0

    fun parse(): Double {
        val value = expression()
        skipSpaces()
        if (position != input.length || !value.isFinite()) throw IllegalArgumentException("Invalid")
        return value
    }

    private fun expression(): Double {
        var value = term()
        while (true) {
            skipSpaces()
            value = when {
                take('+') -> value + term()
                take('-') -> value - term()
                else -> return value
            }
        }
    }

    private fun term(): Double {
        var value = factor()
        while (true) {
            skipSpaces()
            value = when {
                take('*') -> value * factor()
                take('/') -> value / factor()
                else -> return value
            }
        }
    }

    private fun factor(): Double {
        skipSpaces()
        if (take('+')) return factor()
        if (take('-')) return -factor()
        var value = number()
        skipSpaces()
        if (take('%')) value /= 100.0
        return value
    }

    private fun number(): Double {
        skipSpaces()
        val start = position
        var dots = 0
        while (position < input.length && (input[position].isDigit() || input[position] == '.')) {
            if (input[position] == '.') dots++
            if (dots > 1) throw IllegalArgumentException("Invalid number")
            position++
        }
        if (start == position) throw IllegalArgumentException("Number expected")
        return input.substring(start, position).toDouble()
    }

    private fun take(char: Char): Boolean {
        if (position < input.length && input[position] == char) {
            position++
            return true
        }
        return false
    }

    private fun skipSpaces() {
        while (position < input.length && input[position].isWhitespace()) position++
    }
}
