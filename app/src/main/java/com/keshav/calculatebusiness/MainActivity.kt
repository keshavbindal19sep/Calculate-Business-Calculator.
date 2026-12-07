package com.keshav.calculatebusiness

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { CalculatorScreen() } }
    }
}

@Composable
private fun CalculatorScreen() {
    var amountText by remember { mutableStateOf("1000") }
    var customRateText by remember { mutableStateOf("") }
    var rate by remember { mutableFloatStateOf(18f) }
    var mode by remember { mutableStateOf("Add GST") }
    var taxType by remember { mutableStateOf("CGST + SGST") }
    val history = remember { mutableStateListOf<String>() }
    val amount = amountText.toDoubleOrNull() ?: 0.0
    val gstRate = if (rate == -1f) customRateText.toDoubleOrNull() ?: 0.0 else rate.toDouble()
    val result = calculate(amount, gstRate, mode == "Add GST")

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("CALCULATE", style = MaterialTheme.typography.headlineLarge)
        Text("BUSINESS CALCULATOR", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(amountText, { amountText = it }, label = { Text("Amount (₹)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
        Text("GST Rate")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(0f, 5f, 18f, 40f).forEach { r ->
                FilterChip(selected = rate == r, onClick = { rate = r }, label = { Text("${r.toInt()}%") })
            }
            FilterChip(selected = rate == -1f, onClick = { rate = -1f }, label = { Text("Custom") })
        }
        if (rate == -1f) OutlinedTextField(customRateText, { customRateText = it }, label = { Text("Custom GST %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
        Text("Calculation")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = mode == "Add GST", onClick = { mode = "Add GST" }, label = { Text("Add GST") })
            FilterChip(selected = mode == "Remove GST", onClick = { mode = "Remove GST" }, label = { Text("Remove GST") })
        }
        Text("Tax type")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = taxType == "CGST + SGST", onClick = { taxType = "CGST + SGST" }, label = { Text("CGST + SGST") })
            FilterChip(selected = taxType == "IGST", onClick = { taxType = "IGST" }, label = { Text("IGST") })
        }
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Calculation Result", style = MaterialTheme.typography.titleLarge)
                Line("Base amount", result.base)
                Line("GST amount", result.tax)
                if (taxType == "CGST + SGST") {
                    Line("CGST (${gstRate / 2}%)", result.tax / 2)
                    Line("SGST (${gstRate / 2}%)", result.tax / 2)
                } else Line("IGST (${gstRate}%)", result.tax)
                HorizontalDivider()
                Line(if (mode == "Add GST") "Total including GST" else "Amount before GST", result.total)
            }
        }
        Button(onClick = { history.add(0, "${mode}: ₹${fmt(amount)} at ${gstRate}% = ₹${fmt(result.total)}") }, modifier = Modifier.fillMaxWidth(), enabled = amount > 0 && gstRate >= 0) { Text("Save to History") }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Calculation History", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = { history.clear() }) { Text("Clear") }
        }
        if (history.isEmpty()) Text("No calculations yet.")
        history.forEach { Text("• $it") }
        Text("History is temporary and clears when the app process closes.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun Line(label: String, value: Double) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text("₹${fmt(value)}")
    }
}

private data class Result(val base: Double, val tax: Double, val total: Double)

private fun calculate(amount: Double, rate: Double, add: Boolean): Result {
    if (amount < 0 || rate < 0) return Result(0.0, 0.0, 0.0)
    return if (add) {
        val tax = amount * rate / 100.0
        Result(amount, tax, amount + tax)
    } else {
        val base = if (rate == 0.0) amount else amount / (1.0 + rate / 100.0)
        Result(base, amount - base, amount)
    }
}

private fun fmt(value: Double): String = String.format(Locale.US, "%.2f", value)
