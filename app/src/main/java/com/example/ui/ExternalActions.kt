package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder

object ExternalActions {

    fun openWhatsAppOrder(
        context: Context,
        phonePlaceholder: String,
        message: String,
        onFeedback: (String) -> Unit
    ) {
        val digits = phonePlaceholder.filter { it.isDigit() }
        val encoded = URLEncoder.encode(message, "UTF-8")
        val targetUri = if (digits.length >= 10) {
            Uri.parse("https://wa.me/$digits?text=$encoded")
        } else {
            Uri.parse("https://wa.me/?text=$encoded")
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, targetUri)
            context.startActivity(intent)
        } catch (_: Exception) {
            copyToClipboard(context, "Qasim Book Center Order", message)
            onFeedback("WhatsApp not found — order message copied to clipboard.")
        }
    }

    fun openDialer(context: Context, phone: String, onFeedback: (String) -> Unit) {
        val sanitized = phone.filter { it.isDigit() || it == '+' }
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sanitized"))
            context.startActivity(intent)
        } catch (_: Exception) {
            copyToClipboard(context, "Phone", phone)
            onFeedback("Phone number copied: $phone")
        }
    }

    fun openMaps(context: Context, addressQuery: String, onFeedback: (String) -> Unit) {
        val encoded = URLEncoder.encode("Qasim Book Center $addressQuery", "UTF-8")
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded"))
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val webIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://maps.google.com/?q=$encoded")
                )
                context.startActivity(webIntent)
            } catch (_: Exception) {
                onFeedback("Google Maps placeholder — set your shop coordinates in Owner Mode.")
            }
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
