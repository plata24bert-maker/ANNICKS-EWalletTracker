package com.annicks.wallettracker

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.DateFormat
import java.util.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TrackerScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackerScreen() {
    val context = LocalContext.current
    var tab by remember { mutableStateOf(0) }
    var transactions by remember { mutableStateOf(TransactionStore.all(context)) }
    var loadTransactions by remember { mutableStateOf(LoadTransactionStore.all(context)) }
    var showAdd by remember { mutableStateOf(false) }
    var showAddLoad by remember { mutableStateOf(false) }
    var wallet by remember { mutableStateOf("GCash") }
    var direction by remember { mutableStateOf("IN") }
    var amount by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    fun refresh() {
        transactions = TransactionStore.all(context)
        loadTransactions = LoadTransactionStore.all(context)
    }

    val totalIn = transactions.filter { it.direction == "IN" && !it.needsReview }.sumOf { it.amount }
    val totalOut = transactions.filter { it.direction == "OUT" && !it.needsReview }.sumOf { it.amount }
    val loadSales = loadTransactions.filter { it.status == "Completed" }.sumOf { it.sellingPrice }
    val loadCost = loadTransactions.filter { it.status == "Completed" }.sumOf { it.cost }
    val loadProfit = loadTransactions.filter { it.status == "Completed" }.sumOf { it.profit }

    MaterialTheme {
        Scaffold(
            topBar = { TopAppBar(title = { Text("ANNICKS STORE • Tracker") }) },
            floatingActionButton = {
                FloatingActionButton(onClick = {
                    if (tab == 0) showAdd = true else showAddLoad = true
                }) { Text("+") }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                TabRow(selectedTabIndex = tab) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("E-Wallets") })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Load Sales") })
                }
                if (tab == 0) {
                    LazyColumn(
                        Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Card {
                                Column(Modifier.padding(16.dp)) {
                                    Text("E-wallet summary", style = MaterialTheme.typography.titleLarge)
                                    Text("Cash In: ₱${"%,.2f".format(totalIn)}")
                                    Text("Cash Out: ₱${"%,.2f".format(totalOut)}")
                                    Text("Net movement: ₱${"%,.2f".format(totalIn - totalOut)}")
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Enable automatic transaction capture") }
                            Text(
                                "Grant notification access in Android Settings. Only recognizable wallet transaction alerts can be captured.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        item { Text("Supported wallets", style = MaterialTheme.typography.titleLarge) }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("GCash", "Maya", "GoTyme", "MariBank").forEach {
                                    AssistChip(onClick = {}, label = { Text(it) })
                                }
                            }
                        }
                        item { Text("Recent transactions (${transactions.size})", style = MaterialTheme.typography.titleLarge) }
                        if (transactions.isEmpty()) item { Text("No transactions yet. Enable notification access or add one manually.") }
                        items(transactions, key = { it.id.toString() + it.source }) { tx ->
                            Card {
                                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${tx.wallet} • ${tx.direction}", style = MaterialTheme.typography.titleMedium)
                                        Text(if (tx.amount > 0) "₱${"%,.2f".format(tx.amount)}" else "Needs review")
                                    }
                                    Text(tx.details, style = MaterialTheme.typography.bodySmall)
                                    Text(DateFormat.getDateTimeInstance().format(Date(tx.timestamp)), style = MaterialTheme.typography.labelSmall)
                                    if (tx.needsReview) Text(
                                        "Verify this alert before including it in totals.",
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Card {
                                Column(Modifier.padding(16.dp)) {
                                    Text("Prepaid load summary", style = MaterialTheme.typography.titleLarge)
                                    Text("Completed load sales: ₱${"%,.2f".format(loadSales)}")
                                    Text("Load cost: ₱${"%,.2f".format(loadCost)}")
                                    Text("Estimated profit: ₱${"%,.2f".format(loadProfit)}")
                                    Text("Pending / failed sales are excluded from totals.", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        item { Text("Networks: Globe • TM • Smart • TNT • DITO", style = MaterialTheme.typography.bodyMedium) }
                        item { Text("Load transactions (${loadTransactions.size})", style = MaterialTheme.typography.titleLarge) }
                        if (loadTransactions.isEmpty()) item { Text("No load sales yet. Tap + to record your first sale.") }
                        items(loadTransactions, key = { it.id }) { tx ->
                            Card {
                                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${tx.network} • ₱${"%.2f".format(tx.loadAmount)} load", style = MaterialTheme.typography.titleMedium)
                                        AssistChip(onClick = {}, label = { Text(tx.status) })
                                    }
                                    Text("Number: ${tx.mobileNumber}")
                                    Text("Customer paid: ₱${"%.2f".format(tx.sellingPrice)}  |  Cost: ₱${"%.2f".format(tx.cost)}")
                                    Text("Profit: ₱${"%.2f".format(tx.profit)}", color = if (tx.profit >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                                    if (tx.reference.isNotBlank()) Text("Reference: ${tx.reference}", style = MaterialTheme.typography.bodySmall)
                                    Text(DateFormat.getDateTimeInstance().format(Date(tx.timestamp)), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add e-wallet transaction") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Wallet")
                    listOf("GCash", "Maya", "GoTyme", "MariBank").forEach {
                        FilterChip(selected = wallet == it, onClick = { wallet = it }, label = { Text(it) })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = direction == "IN", onClick = { direction = "IN" }, label = { Text("Cash In") })
                        FilterChip(selected = direction == "OUT", onClick = { direction = "OUT" }, label = { Text("Cash Out") })
                    }
                    OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount (PHP)") })
                    OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Reference / notes") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = amount.toDoubleOrNull()
                    if (value != null && value > 0) {
                        val now = System.currentTimeMillis()
                        TransactionStore.add(context, Transaction(now, wallet, direction, value, details.ifBlank { "Manual entry" }, now, "manual"))
                        refresh(); amount = ""; details = ""; showAdd = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }

    if (showAddLoad) {
        AddLoadDialog(
            onDismiss = { showAddLoad = false },
            onSave = { network, phone, load, cost, price, status, ref ->
                val now = System.currentTimeMillis()
                LoadTransactionStore.add(
                    context,
                    LoadTransaction(now, network, phone, load, cost, price, status, ref, now)
                )
                refresh()
                showAddLoad = false
            }
        )
    }
}

@Composable
private fun AddLoadDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Double, Double, Double, String, String) -> Unit
) {
    var network by remember { mutableStateOf("Globe") }
    var phone by remember { mutableStateOf("") }
    var load by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Completed") }
    var reference by remember { mutableStateOf("") }

    val loadValue = load.toDoubleOrNull() ?: 0.0
    val costValue = cost.toDoubleOrNull() ?: 0.0
    val priceValue = price.toDoubleOrNull() ?: 0.0
    val valid = phone.length >= 10 && loadValue > 0 && costValue >= 0 && priceValue >= 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record prepaid load sale") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("Network")
                listOf("Globe", "TM", "Smart", "TNT", "DITO").forEach {
                    FilterChip(selected = network == it, onClick = { network = it }, label = { Text(it) })
                }
                OutlinedTextField(value = phone, onValueChange = { phone = it.filter(Char::isDigit).take(11) }, label = { Text("Customer mobile number") })
                OutlinedTextField(value = load, onValueChange = { load = it }, label = { Text("Load amount (PHP)") })
                OutlinedTextField(value = cost, onValueChange = { cost = it }, label = { Text("Your load cost (PHP)") })
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Customer payment (PHP)") })
                Text("Estimated profit: ₱${"%.2f".format(priceValue - costValue)}", style = MaterialTheme.typography.bodyMedium)
                Text("Status")
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("Completed", "Pending", "Failed").forEach {
                        FilterChip(selected = status == it, onClick = { status = it }, label = { Text(it) })
                    }
                }
                OutlinedTextField(value = reference, onValueChange = { reference = it }, label = { Text("Reference number (optional)") })
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = {
                onSave(network, phone, loadValue, costValue, priceValue, status, reference)
            }) { Text("Save load sale") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
