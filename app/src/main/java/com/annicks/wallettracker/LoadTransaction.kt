package com.annicks.wallettracker

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class LoadTransaction(
    val id: Long,
    val network: String,
    val mobileNumber: String,
    val loadAmount: Double,
    val cost: Double,
    val sellingPrice: Double,
    val status: String,
    val reference: String,
    val timestamp: Long
) {
    val profit: Double get() = sellingPrice - cost

    fun toJson() = JSONObject().apply {
        put("id", id); put("network", network); put("mobileNumber", mobileNumber)
        put("loadAmount", loadAmount); put("cost", cost); put("sellingPrice", sellingPrice)
        put("status", status); put("reference", reference); put("timestamp", timestamp)
    }

    companion object {
        fun fromJson(o: JSONObject) = LoadTransaction(
            o.optLong("id"), o.optString("network"), o.optString("mobileNumber"),
            o.optDouble("loadAmount"), o.optDouble("cost"), o.optDouble("sellingPrice"),
            o.optString("status"), o.optString("reference"), o.optLong("timestamp")
        )
    }
}

object LoadTransactionStore {
    private const val PREFS = "annicks_wallet_local"
    private const val KEY = "load_transactions"

    @Synchronized fun all(context: Context): List<LoadTransaction> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, "[]") ?: "[]"
        val arr = JSONArray(raw)
        return (0 until arr.length()).mapNotNull { i ->
            runCatching { LoadTransaction.fromJson(arr.getJSONObject(i)) }.getOrNull()
        }.sortedByDescending { it.timestamp }
    }

    @Synchronized fun add(context: Context, tx: LoadTransaction) {
        val current = all(context).toMutableList()
        current.add(0, tx)
        val arr = JSONArray()
        current.take(3000).forEach { arr.put(it.toJson()) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, arr.toString()).apply()
    }
}
