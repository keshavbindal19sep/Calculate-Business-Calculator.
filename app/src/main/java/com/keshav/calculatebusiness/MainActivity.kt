package com.keshav.calculatebusiness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Navy = Color(0xFF07152F)
private val Panel = Color(0xFF102448)
private val Blue = Color(0xFF168BFF)
private val Gold = Color(0xFFFFC928)
private val Ink = Color(0xFFF5F8FF)
private val Muted = Color(0xFF9EB2D1)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CalculateApp() }
    }
}

@Composable
private fun CalculateApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    var page by remember { mutableStateOf("Calculator") }
    var expression by remember { mutableStateOf("0") }
    var shownResult by remember { mutableStateOf("") }
    var gstAmount by remember { mutableStateOf("1000") }
    var customRate by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("18") }
    var gstMode by remember { mutableStateOf("Add GST") }
    var taxType by remember { mutableStateOf("CGST + SGST") }
    val history = remember {
        mutableStateListOf<String>().apply {
            context.getSharedPreferences("calculate", 0).getString("history", "")
                ?.lines()?.filter { it.isNotBlank() }?.let { addAll(it) }
        }
    }

    fun saveHistory(item: String) {
        history.add(0, item)
        while (history.size > 50) history.removeAt(history.lastIndex)
        context.getSharedPreferences("calculate", 0).edit()
            .putString("history", history.joinToString("\n")).apply()
    }

    val bg = Modifier.fillMaxSize().background(Navy)
    Column(bg.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("CALCULATE", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Black)
                Text("Simple. Smart. Accurate.", color = Muted, fontSize = 12.sp)
            }
            TextButton(onClick = { page = if (page == "History") "Calculator" else "History" }) {
                Text(if (page == "History") "Calculator" else "History", color = Gold)
            }
        }
        if (page == "History") {
            Text("Calculation History", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (history.isEmpty()) Text("No calculations yet.", color = Muted)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                items(history) { item ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
                        Text(item, color = Ink, modifier = Modifier.padding(14.dp), fontSize = 14.sp)
                    }
                }
            }
            OutlinedButton(onClick = {
                history.clear()
                context.getSharedPreferences("calculate", 0).edit().remove("history").apply()
            }, modifier = Modifier.fillMaxWidth()) { Text("Clear history", color = Gold) }
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Calculator", "GST").forEach { tab ->
                    val selected = page == tab
                    Button(
                        onClick = { page = tab },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) Blue else Panel,
                            contentColor = Ink
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text(tab, fontWeight = FontWeight.Bold) }
                }
            }
            if (page == "Calculator") {
                Card(
                    modifier = Modifier.fillMaxWidth().weight(0.85f),
                    colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.Bottom, horizontalAlignment = Alignment.End) {
                        Text("STANDARD CALCULATOR", color = Muted, fontSize = 11.sp, letterSpacing = 1.4.sp)
                        Spacer(Modifier.height(16.dp))
                        Text(expression, color = Ink, fontSize = 34.sp, textAlign = TextAlign.End, maxLines = 2)
                        Spacer(Modifier.height(8.dp))
                        Text(shownResult, color = Gold, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                val rows = listOf(
                    listOf("AC", "DEL", "%", "÷"),
                    listOf("7", "8", "9", "×"),
                    listOf("4", "5", "6", "−"),
                    listOf("1", "2", "3", "+"),
                    listOf("(", "0", ".", "=")
                )
                rows.forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        row.forEach { key ->
                            val isAction = key in listOf("÷", "×", "−", "+", "=")
                            val isUtility = key in listOf("AC", "DEL", "%", "(", ")")
                            Button(
                                onClick = {
                                    when (key) {
                                        "AC" -> { expression = "0"; shownResult = "" }
                                        "DEL" -> { expression = if (expression.length <= 1) "0" else expression.dropLast(1); shownResult = "" }
                                        "=" -> {
                                            try {
                                                val value = ExpressionParser(expression).parse()
                                                shownResult = format(value)
                                                saveHistory("$expression = $shownResult")
                                                expression = shownResult
                                            } catch (_: Exception) { shownResult = "Invalid expression" }
                                        }
                                        else -> {
                                            val token = when (key) { "÷" -> "/"; "×" -> "*"; "−" -> "-"; else -> key }
                                            expression = if (expression == "0" && token !in listOf(".", "+", "-", "*", "/", "%")) token
                                                else expression + token
                                            shownResult = ""
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f).height(62.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        key == "=" -> Gold
                                        isAction -> Blue
                                        isUtility -> Color(0xFF203B66)
                                        else -> Panel
                                    },
                                    contentColor = if (key == "=") Navy else Ink
                                ),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(key, fontSize = if (key.length > 2) 17.sp else 22.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                Text("GST Calculator", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = gstAmount, onValueChange = { gstAmount = it },
                    label = { Text("Amount (₹)") }, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                Text("GST rate", color = Muted)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("0", "5", "18", "40", "Custom").forEach { r ->
                        FilterChip(selected = rate == r, onClick = { rate = r }, label = { Text(if (r == "Custom") r else "$r%") })
                    }
                }
                if (rate == "Custom") OutlinedTextField(
                    customRate, { customRate = it }, label = { Text("Custom GST %") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Add GST", "Remove GST").forEach { m ->
                        FilterChip(selected = gstMode == m, onClick = { gstMode = m }, label = { Text(m) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("CGST + SGST", "IGST").forEach { t ->
                        FilterChip(selected = taxType == t, onClick = { taxType = t }, label = { Text(t) })
                    }
                }
                val amount = gstAmount.toDoubleOrNull() ?: 0.0
                val gstRate = if (rate == "Custom") customRate.toDoubleOrNull() ?: 0.0 else rate.toDoubleOrNull() ?: 0.0
                val base = if (gstMode == "Add GST" || gstRate == 0.0) amount else amount / (1 + gstRate / 100)
                val tax = if (gstMode == "Add GST") amount * gstRate / 100 else amount - base
                val total = if (gstMode == "Add GST") amount + tax else amount
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GLine("Base amount", base)
                        GLine("GST amount", tax)
                        if (taxType == "IGST") GLine("IGST ($gstRate%)", tax)
                        else {
                            GLine("CGST (${formatRate(gstRate / 2)}%)", tax / 2)
                            GLine("SGST (${formatRate(gstRate / 2)}%)", tax / 2)
                        }
                        HorizontalDivider(color = Muted)
                        GLine(if (gstMode == "Add GST") "Total including GST" else "Amount before GST", total, true)
                    }
                }
                Button(onClick = { saveHistory("$gstMode | ₹${formatRate(amount)} | GST $gstRate% | Total ₹${formatRate(total)}") }, modifier = Modifier.fillMaxWidth()) {
                    Text("Save GST calculation to history")
                }
            }
        }
    }
}

@Composable
private fun GLine(label: String, value: Double, strong: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = if (strong) Gold else Muted, fontWeight = if (strong) FontWeight.Bold else FontWeight.Normal)
        Text("₹${formatRate(value)}", color = Ink, fontWeight = FontWeight.Bold)
    }
}

private fun formatRate(value: Double): String = String.format(Locale.US, "%.2f", value)
private fun format(value: Double): String {
    if (!value.isFinite()) throw ArithmeticException("Not finite")
    return if (value % 1.0 == 0.0) value.toLong().toString() else String.format(Locale.US, "%.8f", value).trimEnd('0').trimEnd('.')
}

private class ExpressionParser(private val input: String) {
    private var pos = 0
    fun parse(): Double {
        val value = expression()
        skipSpaces()
        if (pos != input.length || !value.isFinite()) throw IllegalArgumentException("Invalid")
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
        var value = if (take('(')) {
            val nested = expression()
            skipSpaces()
            if (!take(')')) throw IllegalArgumentException("Missing )")
            nested
        } else number()
        skipSpaces()
        if (take('%')) value /= 100.0
        return value
    }
    private fun number(): Double {
        skipSpaces()
        val start = pos
        var dots = 0
        while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) {
            if (input[pos] == '.') dots++
            if (dots > 1) throw IllegalArgumentException("Invalid number")
            pos++
        }
        if (start == pos) throw IllegalArgumentException("Number expected")
        return input.substring(start, pos).toDouble()
    }
    private fun take(c: Char): Boolean {
        if (pos < input.length && input[pos] == c) { pos++; return true }
        return false
    }
    private fun skipSpaces() { while (pos < input.length && input[pos].isWhitespace()) pos++ }
}
