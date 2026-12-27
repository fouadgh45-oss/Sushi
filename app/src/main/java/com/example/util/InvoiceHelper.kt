package com.example.util

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.local.MenuSeeder
import com.example.data.local.OrderWithItems
import com.example.data.model.OrderType
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object InvoiceHelper {

    fun formatDateTime(millis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun formatTime(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date(millis))
    }

    fun buildTextInvoice(orderWithItems: OrderWithItems, strings: AppStrings): String {
        val o = orderWithItems.order
        val type = runCatching { OrderType.valueOf(o.orderType) }.getOrDefault(OrderType.SUR_PLACE)
        return buildString {
            appendLine("════════════════════")
            appendLine("   🍣 ${MenuSeeder.RESTAURANT_NAME} 🍣")
            appendLine("   ${MenuSeeder.RESTAURANT_SLOGAN}")
            appendLine("════════════════════")
            appendLine("${strings.orderNumber}: ${o.orderNumber}")
            appendLine("${strings.dateLabel}: ${formatDateTime(o.createdAtMillis)}")
            appendLine("Service: ${type.label(strings)}${if (o.tableNumber.isNotBlank()) " • Table ${o.tableNumber}" else ""}")
            if (o.customerName.isNotBlank()) appendLine("Client: ${o.customerName}")
            if (o.customerPhone.isNotBlank()) appendLine("Tél: ${o.customerPhone}")
            appendLine("────────────────────")
            orderWithItems.items.forEach { item ->
                val lineTotal = item.quantity * item.unitPriceMad
                appendLine("${item.quantity}x ${item.productName} — $lineTotal DH")
                if (item.note.isNotBlank()) {
                    appendLine("   ↳ ${item.note}")
                }
            }
            if (o.generalNote.isNotBlank()) {
                appendLine("────────────────────")
                appendLine("Note: ${o.generalNote}")
            }
            appendLine("════════════════════")
            appendLine("${strings.total.uppercase(Locale.getDefault())}: ${o.totalMad} MAD")
            appendLine("════════════════════")
            appendLine(MenuSeeder.RESTAURANT_ADDRESS)
            appendLine("WhatsApp: ${MenuSeeder.RESTAURANT_WHATSAPP}")
            appendLine("Fix: ${MenuSeeder.RESTAURANT_PHONE}")
            appendLine("Merci pour votre confiance!")
        }
    }

    fun shareViaWhatsApp(context: Context, orderWithItems: OrderWithItems, strings: AppStrings) {
        val text = buildTextInvoice(orderWithItems, strings)
        val whatsappIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(whatsappIntent)
        } catch (_: Exception) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(fallback, strings.shareWhatsApp).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }

    fun shareTextBackup(context: Context, jsonContent: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_SUBJECT, "YANISUSHI POS Backup")
            putExtra(Intent.EXTRA_TEXT, jsonContent)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun printInvoice(context: Context, orderWithItems: OrderWithItems, strings: AppStrings) {
        val o = orderWithItems.order
        val type = runCatching { OrderType.valueOf(o.orderType) }.getOrDefault(OrderType.SUR_PLACE)
        val rowsHtml = orderWithItems.items.joinToString("\n") { item ->
            val sub = item.quantity * item.unitPriceMad
            val noteHtml = if (item.note.isNotBlank()) "<div class='note'>↳ ${escapeHtml(item.note)}</div>" else ""
            "<tr><td><strong>${item.quantity}x</strong> ${escapeHtml(item.productName)}$noteHtml</td><td class='right'>$sub DH</td></tr>"
        }
        val html = """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8" />
              <style>
                body { font-family: sans-serif; color: #111; max-width: 320px; margin: 0 auto; padding: 12px; font-size: 13px; }
                h1 { text-align: center; margin: 0; font-size: 22px; letter-spacing: 2px; }
                .sub { text-align: center; font-size: 11px; color: #555; margin-bottom: 10px; }
                hr { border: none; border-top: 1px dashed #333; margin: 10px 0; }
                table { width: 100%; border-collapse: collapse; }
                td { padding: 5px 0; vertical-align: top; }
                .right { text-align: right; white-space: nowrap; }
                .note { font-size: 11px; color: #555; font-style: italic; }
                .total { font-size: 18px; font-weight: bold; }
                .footer { text-align: center; font-size: 11px; margin-top: 14px; color: #444; }
              </style>
            </head>
            <body>
              <h1>${MenuSeeder.RESTAURANT_NAME}</h1>
              <div class="sub">${MenuSeeder.RESTAURANT_SLOGAN}</div>
              <hr />
              <div><strong>${escapeHtml(strings.orderNumber)}:</strong> ${escapeHtml(o.orderNumber)}</div>
              <div><strong>${escapeHtml(strings.dateLabel)}:</strong> ${escapeHtml(formatDateTime(o.createdAtMillis))}</div>
              <div><strong>Service:</strong> ${escapeHtml(type.label(strings))}${if (o.tableNumber.isNotBlank()) " — Table ${escapeHtml(o.tableNumber)}" else ""}</div>
              ${if (o.customerName.isNotBlank()) "<div><strong>Client:</strong> ${escapeHtml(o.customerName)}</div>" else ""}
              ${if (o.customerPhone.isNotBlank()) "<div><strong>Tél:</strong> ${escapeHtml(o.customerPhone)}</div>" else ""}
              <hr />
              <table>$rowsHtml</table>
              ${if (o.generalNote.isNotBlank()) "<hr /><div class='note'>Note: ${escapeHtml(o.generalNote)}</div>" else ""}
              <hr />
              <table>
                <tr><td class="total">${escapeHtml(strings.total.uppercase(Locale.getDefault()))}</td><td class="right total">${o.totalMad} MAD</td></tr>
              </table>
              <div class="footer">
                ${escapeHtml(MenuSeeder.RESTAURANT_ADDRESS)}<br />
                WhatsApp: ${escapeHtml(MenuSeeder.RESTAURANT_WHATSAPP)}<br />
                Fix: ${escapeHtml(MenuSeeder.RESTAURANT_PHONE)}<br /><br />
                Merci pour votre confiance !
              </div>
            </body>
            </html>
        """.trimIndent()

        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val adapter = webView.createPrintDocumentAdapter("YANISUSHI_${o.orderNumber}")
                printManager.print("Facture_${o.orderNumber}", adapter, PrintAttributes.Builder().build())
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }

    private fun escapeHtml(text: String): String =
        text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
}
