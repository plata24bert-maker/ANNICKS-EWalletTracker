package com.annicks.wallettracker

import org.json.JSONObject

data class Transaction(
    val id: Long, val wallet: String, val direction: String, val amount: Double,
    val details: String, val timestamp: Long, val source: String, val needsReview: Boolean = false
) {
    fun toJson() = JSONObject().apply {
        put("id", id); put("wallet", wallet); put("direction", direction)
        put("amount", amount); put("details", details); put("timestamp", timestamp)
        put("source", source); put("needsReview", needsReview)
    }
    companion object {
        fun fromJson(o: JSONObject) = Transaction(
            o.optLong("id"), o.optString("wallet"), o.optString("direction"),
            o.optDouble("amount"), o.optString("details"), o.optLong("timestamp"),
            o.optString("source"), o.optBoolean("needsReview")
        )
    }
}
