package com.annicks.wallettracker

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.os.Bundle
import java.util.Locale

class WalletNotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras: Bundle = sbn.notification.extras
        val title = extras.getCharSequence("android.title")?.toString().orEmpty()
        val text = extras.getCharSequence("android.text")?.toString().orEmpty()
        val big = extras.getCharSequence("android.bigText")?.toString().orEmpty()
        val content = listOf(title, text, big).filter { it.isNotBlank() }.distinct().joinToString(" — ")
        if (content.isBlank()) return

        val wallet = detectWallet(content, sbn.packageName) ?: return
        val lower = content.lowercase(Locale.ROOT)
        val amountRegex = Regex("(?i)(?:₱|PHP\\s*)\\s*([0-9][0-9,]*(?:\\.\\d{1,2})?)|([0-9][0-9,]*(?:\\.\\d{1,2})?)\\s*(?:PHP|pesos?)")
        val amountMatch = amountRegex.find(content)
        val amountText = amountMatch?.groupValues?.drop(1)?.firstOrNull { it.isNotBlank() } ?: ""
        val amount = amountText.replace(",", "").toDoubleOrNull() ?: 0.0
        val direction = when {
            listOf("cash in", "received", "credited", "you got", "deposit", "sent you").any { it in lower } -> "IN"
            listOf("cash out", "paid", "payment", "sent", "transferred", "withdraw", "debited", "purchase").any { it in lower } -> "OUT"
            else -> "REVIEW"
        }
        val looksLikeTransaction = amountMatch != null ||
            listOf("transaction", "cash in", "cash out", "received", "sent", "paid", "payment", "transfer").any { it in lower }
        if (!looksLikeTransaction) return

        TransactionStore.add(this, Transaction(
            id = sbn.postTime, wallet = wallet, direction = direction, amount = amount,
            details = content.take(500), timestamp = sbn.postTime, source = sbn.packageName,
            needsReview = amount == 0.0 || direction == "REVIEW"
        ))
    }

    private fun detectWallet(message: String, pkg: String): String? {
        val s = (message + " " + pkg).lowercase(Locale.ROOT)
        return when {
            "gcash" in s || "globe.gcash" in s -> "GCash"
            "maya" in s -> "Maya"
            "gotyme" in s || "go tyme" in s -> "GoTyme"
            "maribank" in s || "mari bank" in s -> "MariBank"
            else -> null
        }
    }
}
