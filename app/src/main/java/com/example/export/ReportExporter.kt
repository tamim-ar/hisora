package com.example.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.TransactionType
import com.example.domain.PeriodMetrics
import com.example.domain.formatCurrency
import com.example.domain.formatDateDisplay
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

enum class ExportFormat(val extension: String, val mimeType: String, val label: String) {
    CSV("csv", "text/csv", "CSV"),
    EXCEL("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "Excel (.xlsx)"),
    PDF("pdf", "application/pdf", "PDF")
}

object ReportExporter {

    fun generateBytes(
        format: ExportFormat,
        title: String,
        currencySymbol: String,
        metrics: PeriodMetrics
    ): ByteArray = when (format) {
        ExportFormat.CSV -> buildCsvBytes(title, currencySymbol, metrics)
        ExportFormat.EXCEL -> buildExcelXlsxBytes(title, currencySymbol, metrics)
        ExportFormat.PDF -> buildPdfBytes(title, currencySymbol, metrics)
    }

    fun writeToCacheForShare(context: Context, fileName: String, bytes: ByteArray): Uri {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val target = File(exportDir, fileName)
        target.writeBytes(bytes)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", target)
    }

    fun writeToUri(context: Context, uri: Uri, bytes: ByteArray) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(bytes)
            out.flush()
        } ?: error("Unable to open output stream for selected location.")
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    private fun buildCsvBytes(
        title: String,
        currencySymbol: String,
        metrics: PeriodMetrics
    ): ByteArray {
        val sb = StringBuilder()
        sb.appendLine("Hisora Financial Report,${csvEscape(title)}")
        sb.appendLine("Period,${csvEscape(metrics.label)}")
        sb.appendLine("Formula,Total Income = Sum of All Income Transactions; Total Expenses = Sum of All Expense Transactions; Net Savings = Total Income - Total Expenses")
        sb.appendLine()
        sb.appendLine("Summary Metric,Amount ($currencySymbol)")
        sb.appendLine("Total Income,${String.format(Locale.US, "%.2f", metrics.totalIncome)}")
        sb.appendLine("Total Expenses,${String.format(Locale.US, "%.2f", metrics.totalExpenses)}")
        sb.appendLine("Net Savings,${String.format(Locale.US, "%.2f", metrics.netSavings)}")
        sb.appendLine()
        sb.appendLine("Expense Category Distribution,Amount ($currencySymbol),Share (%)")
        metrics.expenseDistribution.forEach { slice ->
            sb.appendLine("${csvEscape(slice.name)},${String.format(Locale.US, "%.2f", slice.amount)},${String.format(Locale.US, "%.1f", slice.percentage)}%")
        }
        sb.appendLine()
        sb.appendLine("Income Source Distribution,Amount ($currencySymbol),Share (%)")
        metrics.incomeDistribution.forEach { slice ->
            sb.appendLine("${csvEscape(slice.name)},${String.format(Locale.US, "%.2f", slice.amount)},${String.format(Locale.US, "%.1f", slice.percentage)}%")
        }
        sb.appendLine()
        sb.appendLine("Transaction ID,Date,Type,Category/Source,Payment Method,Amount ($currencySymbol),Description")
        metrics.transactions.forEach { tx ->
            val bucket = if (tx.parsedType == TransactionType.INCOME) {
                tx.sourceName ?: "Income"
            } else {
                tx.categoryName ?: "Expense"
            }
            sb.appendLine(
                listOf(
                    csvEscape(tx.id),
                    csvEscape(tx.dateKey),
                    csvEscape(tx.parsedType.label),
                    csvEscape(bucket),
                    csvEscape(tx.paymentMethodName),
                    String.format(Locale.US, "%.2f", tx.amount),
                    csvEscape(tx.description)
                ).joinToString(",")
            )
        }
        return sb.toString().toByteArray(Charsets.UTF_8)
    }

    private fun xmlEscape(value: String): String = buildString(value.length) {
        for (ch in value) {
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                else -> {
                    val code = ch.code
                    if (code == 0x9 || code == 0xA || code == 0xD || code >= 0x20) {
                        append(ch)
                    }
                }
            }
        }
    }

    private fun colName(indexZeroBased: Int): String {
        var n = indexZeroBased + 1
        val sb = StringBuilder()
        while (n > 0) {
            val rem = (n - 1) % 26
            sb.append(('A'.code + rem).toChar())
            n = (n - 1) / 26
        }
        return sb.reverse().toString()
    }

    private fun buildExcelXlsxBytes(
        title: String,
        currencySymbol: String,
        metrics: PeriodMetrics
    ): ByteArray {
        val rows = mutableListOf<List<Any>>()
        rows.add(listOf("Hisora Financial Report", title))
        rows.add(listOf("Period", metrics.label))
        rows.add(listOf("Currency", currencySymbol))
        rows.add(emptyList())
        rows.add(listOf("Metric", "Amount"))
        rows.add(listOf("Total Income (= Sum of Income)", metrics.totalIncome))
        rows.add(listOf("Total Expenses (= Sum of Expenses)", metrics.totalExpenses))
        rows.add(listOf("Net Savings (= Total Income - Total Expenses)", metrics.netSavings))
        rows.add(emptyList())
        rows.add(listOf("Expense Category", "Amount", "Percentage"))
        metrics.expenseDistribution.forEach {
            rows.add(listOf(it.name, it.amount, it.percentage / 100.0))
        }
        rows.add(emptyList())
        rows.add(listOf("Date", "Type", "Category / Source", "Payment Method", "Amount", "Description", "Transaction ID"))
        metrics.transactions.forEach { tx ->
            val bucket = if (tx.parsedType == TransactionType.INCOME) {
                tx.sourceName ?: "Income"
            } else {
                tx.categoryName ?: "Expense"
            }
            rows.add(
                listOf(
                    tx.dateKey,
                    tx.parsedType.label,
                    bucket,
                    tx.paymentMethodName,
                    tx.amount,
                    tx.description,
                    tx.id
                )
            )
        }

        val sheetXml = buildString {
            append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>""")
            rows.forEachIndexed { rowIdx, cells ->
                val rowNum = rowIdx + 1
                append("""<row r="$rowNum">""")
                cells.forEachIndexed { colIdx, value ->
                    val ref = "${colName(colIdx)}$rowNum"
                    when (value) {
                        is Number -> {
                            val d = value.toDouble().let { if (it.isFinite()) it else 0.0 }
                            append("""<c r="$ref"><v>$d</v></c>""")
                        }
                        else -> append("""<c r="$ref" t="inlineStr"><is><t>${xmlEscape(value.toString())}</t></is></c>""")
                    }
                }
                append("</row>")
            }
            append("</sheetData></worksheet>")
        }

        val contentTypes = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>""".trimIndent()

        val rootRels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>""".trimIndent()

        val workbookXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="Hisora Report" sheetId="1" r:id="rId1"/>
  </sheets>
</workbook>""".trimIndent()

        val workbookRels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>""".trimIndent()

        val stylesXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="1"><font><sz val="11"/><name val="Calibri"/></font></fonts>
  <fills count="1"><fill><patternFill patternType="none"/></fill></fills>
  <borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/></cellXfs>
</styleSheet>""".trimIndent()

        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            fun addEntry(name: String, content: String) {
                zos.putNextEntry(ZipEntry(name))
                zos.write(content.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
            addEntry("[Content_Types].xml", contentTypes)
            addEntry("_rels/.rels", rootRels)
            addEntry("xl/workbook.xml", workbookXml)
            addEntry("xl/_rels/workbook.xml.rels", workbookRels)
            addEntry("xl/styles.xml", stylesXml)
            addEntry("xl/worksheets/sheet1.xml", sheetXml)
        }
        return baos.toByteArray()
    }

    private fun buildPdfBytes(
        title: String,
        currencySymbol: String,
        metrics: PeriodMetrics
    ): ByteArray {
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 36f

        val headerBgPaint = Paint().apply { color = Color.rgb(14, 77, 59) }
        val cardBgPaint = Paint().apply { color = Color.rgb(243, 246, 243) }
        val linePaint = Paint().apply {
            color = Color.rgb(215, 222, 217)
            strokeWidth = 1f
        }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subTitlePaint = Paint().apply {
            color = Color.rgb(210, 238, 224)
            textSize = 11f
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(14, 77, 59)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(25, 32, 28)
            textSize = 10f
        }
        val mutedPaint = Paint().apply {
            color = Color.rgb(90, 104, 97)
            textSize = 9.5f
        }
        val boldPaint = Paint().apply {
            color = Color.rgb(25, 32, 28)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = 0f

        // Header Banner
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 82f, headerBgPaint)
        canvas.drawText("Hisora — $title", margin, 36f, titlePaint)
        canvas.drawText("Period: ${metrics.label}   •   Generated: ${formatDateDisplay(System.currentTimeMillis())}", margin, 58f, subTitlePaint)
        y = 108f

        // Summary KPI Box
        canvas.drawRoundRect(margin, y, pageWidth - margin, y + 72f, 8f, 8f, cardBgPaint)
        canvas.drawText("Total Income", margin + 16f, y + 22f, mutedPaint)
        canvas.drawText(formatCurrency(metrics.totalIncome, currencySymbol), margin + 16f, y + 42f, boldPaint)

        canvas.drawText("Total Expenses", margin + 190f, y + 22f, mutedPaint)
        canvas.drawText(formatCurrency(metrics.totalExpenses, currencySymbol), margin + 190f, y + 42f, boldPaint)

        canvas.drawText("Net Savings", margin + 365f, y + 22f, mutedPaint)
        canvas.drawText(formatCurrency(metrics.netSavings, currencySymbol), margin + 365f, y + 42f, boldPaint)
        canvas.drawText("Net Savings = Total Income − Total Expenses", margin + 16f, y + 60f, mutedPaint)
        y += 94f

        // Expense Distribution
        canvas.drawText("Expense Category Distribution", margin, y, sectionPaint)
        y += 16f
        if (metrics.expenseDistribution.isEmpty()) {
            canvas.drawText("No expenses recorded in this period.", margin, y, mutedPaint)
            y += 18f
        } else {
            metrics.expenseDistribution.take(12).forEach { slice ->
                canvas.drawText(slice.name.take(30), margin, y, bodyPaint)
                canvas.drawText(
                    "${formatCurrency(slice.amount, currencySymbol)} (${String.format(Locale.US, "%.1f", slice.percentage)}%)",
                    pageWidth - margin - 140f,
                    y,
                    bodyPaint
                )
                y += 15f
            }
        }
        y += 12f

        val rightBodyPaint = Paint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }
        val rightBoldPaint = Paint(boldPaint).apply { textAlign = Paint.Align.RIGHT }

        fun drawTransactionsHeader() {
            canvas.drawText("Transactions (${metrics.transactions.size})", margin, y, sectionPaint)
            y += 16f
            canvas.drawText("Date", margin, y, boldPaint)
            canvas.drawText("Type", margin + 68f, y, boldPaint)
            canvas.drawText("Category / Source", margin + 120f, y, boldPaint)
            canvas.drawText("Method", margin + 235f, y, boldPaint)
            canvas.drawText("Description", margin + 320f, y, boldPaint)
            canvas.drawText("Amount", pageWidth - margin, y, rightBoldPaint)
            y += 6f
            canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
            y += 14f
        }

        drawTransactionsHeader()
        metrics.transactions.forEach { tx ->
            if (y > pageHeight - 48f) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 44f
                drawTransactionsHeader()
            }
            val bucket = if (tx.parsedType == TransactionType.INCOME) {
                tx.sourceName ?: "Income"
            } else {
                tx.categoryName ?: "Expense"
            }
            canvas.drawText(tx.dateKey, margin, y, bodyPaint)
            canvas.drawText(tx.parsedType.label, margin + 68f, y, bodyPaint)
            canvas.drawText(bucket.take(18), margin + 120f, y, bodyPaint)
            canvas.drawText(tx.paymentMethodName.take(13), margin + 235f, y, bodyPaint)
            canvas.drawText(tx.description.ifBlank { "-" }.take(18), margin + 320f, y, bodyPaint)
            canvas.drawText(formatCurrency(tx.amount, currencySymbol), pageWidth - margin, y, rightBodyPaint)
            y += 15f
        }

        doc.finishPage(page)
        val out = ByteArrayOutputStream()
        doc.writeTo(out)
        doc.close()
        return out.toByteArray()
    }
}
