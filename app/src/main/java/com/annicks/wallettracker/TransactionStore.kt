package com.annicks.wallettracker

import android.content.Context
import org.json.JSONArray

object TransactionStore {
    private const val PREFS = "annicks_wallet_local"
    private const val KEY = "transactions"

    @Synchronized fun all(context: Context): List<Transaction> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val arr = JSONArray(raw)
        return (0 until arr.length()).mapNotNull { i ->
            runCatching { Transaction.fromJson(arr.getJSONObject(i)) }.getOrNull()
        }.sortedByDescending { it.timestamp }
    }

    @Synchronized fun add(context: Context, tx: Transaction) {
        val current = all(context).toMutableList()
        if (current.any { it.source == tx.source && it.details == tx.details && kotlin.math.abs(it.timestamp - tx.timestamp) < 120_000 }) return
        current.add(0, tx)
        val arr = JSONArray()
        current.take(2000).forEach { arr.put(it.toJson()) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, arr.toString()).apply()
    }
}
