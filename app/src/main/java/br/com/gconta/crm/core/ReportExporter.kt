package br.com.gconta.crm.core

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import br.com.gconta.crm.data.model.AuditLog
import br.com.gconta.crm.data.model.ClientRequest
import br.com.gconta.crm.data.model.PaymentTransaction
import br.com.gconta.crm.data.model.TaxDeadline
import br.com.gconta.crm.data.model.UserProfile
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ExportFormat { PDF, CSV, EXCEL }

object ReportExporter {
    private val brlFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val dateTimeFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    fun generateMonthlyReportFile(
        context: Context,
        format: ExportFormat,
        strings: AppStrings,
        operatorEmail: String,
        requests: List<ClientRequest>,
        deadlines: List<TaxDeadline>,
        payments: List<PaymentTransaction>
    ): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        return when (format) {
            ExportFormat.PDF -> {
                val file = File(dir, "GConta_Relatorio_$stamp.pdf")
                writePdfReport(file, strings, operatorEmail, requests, deadlines, payments)
                file
            }
            ExportFormat.CSV -> {
                val file = File(dir, "GConta_Relatorio_$stamp.csv")
                writeCsvReport(file, strings, requests, deadlines, payments)
                file
            }
            ExportFormat.EXCEL -> {
                val file = File(dir, "GConta_Relatorio_$stamp.xls")
                writeExcelXmlReport(file, strings, requests, deadlines, payments)
                file
            }
        }
    }

    fun generateAdminActivityReportFile(
        context: Context,
        format: ExportFormat,
        strings: AppStrings,
        operatorEmail: String,
        users: List<UserProfile>,
        auditLogs: List<AuditLog>,
        requests: List<ClientRequest>,
        deadlines: List<TaxDeadline>,
        payments: List<PaymentTransaction>
    ): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        return when (format) {
            ExportFormat.CSV -> {
                val file = File(dir, "GConta_Admin_Atividade_$stamp.csv")
                val sb = StringBuilder()
                sb.append('\uFEFF')
                sb.appendLine("Section,ActorOrClient,ActionOrTitle,RoleOrStatus,Details,Timestamp")
                users.forEach { u ->
                    sb.appendLine(
                        csvRow(
                            "RBAC_USER",
                            u.email,
                            u.displayName,
                            "${u.role}/${if (u.active) "ACTIVE" else "SUSPENDED"}",
                            "2FA=${u.twoFactorEnabled} LGPD=${u.lgpdConsentAccepted}",
                            u.updatedAt?.toDate()?.let { dateTimeFormat.format(it) } ?: "-"
                        )
                    )
                }
                auditLogs.forEach { log ->
                    sb.appendLine(
                        csvRow(
                            "AUDIT_LOG",
                            log.actorEmail,
                            log.action,
                            log.complianceStandard,
                            log.details,
                            log.createdAt?.toDate()?.let { dateTimeFormat.format(it) } ?: "-"
                        )
                    )
                }
                requests.forEach { r ->
                    sb.appendLine(
                        csvRow(
                            "REQUEST",
                            r.clientName,
                            r.title,
                            r.status,
                            "${r.category}/${r.taxRegime}/${r.priority}",
                            if (r.dueDateEpochMs > 0) dateFormat.format(Date(r.dueDateEpochMs)) else "-"
                        )
                    )
                }
                file.writeText(sb.toString(), Charsets.UTF_8)
                file
            }
            else -> {
                val file = File(dir, "GConta_Admin_Atividade_$stamp.pdf")
                writeAdminPdfReport(file, strings, operatorEmail, users, auditLogs, requests, deadlines, payments)
                file
            }
        }
    }

    fun writeToUri(context: Context, sourceFile: File, targetUri: Uri) {
        context.contentResolver.openOutputStream(targetUri)?.use { out ->
            sourceFile.inputStream().use { input -> input.copyTo(out) }
        }
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    private fun writeAdminPdfReport(
        file: File,
        strings: AppStrings,
        operatorEmail: String,
        users: List<UserProfile>,
        auditLogs: List<AuditLog>,
        requests: List<ClientRequest>,
        deadlines: List<TaxDeadline>,
        payments: List<PaymentTransaction>
    ) {
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas: Canvas = page.canvas

        val headerBg = Paint().apply { color = Color.rgb(15, 30, 46) }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 17f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint().apply {
            color = Color.rgb(16, 185, 129)
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(15, 30, 46)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 10f
        }

        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 82f, headerBg)
        canvas.drawText("GConta CRM â€” ${strings.adminActivityReportTitle}", 32f, 36f, titlePaint)
        canvas.drawText(
            "${dateTimeFormat.format(Date())}  |  Admin: $operatorEmail  |  RBAC & Audit",
            32f,
            58f,
            subPaint
        )

        var y = 112f
        fun nextPageIfNeeded(needed: Float = 24f) {
            if (y + needed > pageHeight - 40f) {
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 48f
            }
        }

        val completedReq = requests.count { it.status == "COMPLETED" }
        val slaRate = if (requests.isEmpty()) 100 else (completedReq * 100) / requests.size
        val filedDeadlines = deadlines.count { it.status == "FILED" }
        val paidBilling = payments.filter { it.status == "PAID" }.sumOf { it.amountBrl }

        canvas.drawText(strings.adminPerformanceMetrics, 32f, y, sectionPaint)
        y += 18f
        canvas.drawText("â€¢ ${strings.slaCompliance}: $slaRate% ($completedReq/${requests.size})", 36f, y, bodyPaint)
        y += 15f
        canvas.drawText("â€¢ ${strings.tabDeadlines}: $filedDeadlines/${deadlines.size} ${strings.markFiled}", 36f, y, bodyPaint)
        y += 15f
        canvas.drawText("â€¢ ${strings.paid}: ${brlFormat.format(paidBilling)}  |  ${strings.auditTrailTitle}: ${auditLogs.size}", 36f, y, bodyPaint)
        y += 26f

        nextPageIfNeeded(40f)
        canvas.drawText(strings.rbacTitle, 32f, y, sectionPaint)
        y += 16f
        users.take(20).forEach { u ->
            nextPageIfNeeded()
            val state = if (u.active) "ACTIVE" else "SUSPENDED"
            canvas.drawText(
                "[${u.role} | $state] ${u.displayName} <${u.email}> â€¢ 2FA=${u.twoFactorEnabled}",
                36f,
                y,
                bodyPaint
            )
            y += 14f
        }
        y += 14f

        nextPageIfNeeded(40f)
        canvas.drawText(strings.auditTrailTitle, 32f, y, sectionPaint)
        y += 16f
        auditLogs.take(25).forEach { log ->
            nextPageIfNeeded()
            val ts = log.createdAt?.toDate()?.let { dateTimeFormat.format(it) } ?: "-"
            canvas.drawText(
                "[$ts] ${log.complianceStandard} â€¢ ${log.action} â€¢ ${log.details.take(55)}",
                36f,
                y,
                bodyPaint
            )
            y += 14f
        }

        pdf.finishPage(page)
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
    }

    private fun writePdfReport(
        file: File,
        strings: AppStrings,
        operatorEmail: String,
        requests: List<ClientRequest>,
        deadlines: List<TaxDeadline>,
        payments: List<PaymentTransaction>
    ) {
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas: Canvas = page.canvas

        val headerBg = Paint().apply { color = Color.rgb(15, 30, 46) }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subPaint = Paint().apply {
            color = Color.rgb(16, 185, 129)
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(15, 30, 46)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 10f
        }
        val mutedPaint = Paint().apply {
            color = Color.rgb(100, 116, 139)
            textSize = 9f
        }

        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 82f, headerBg)
        canvas.drawText("GConta CRM â€” ${strings.exportMonthlyReport}", 32f, 36f, titlePaint)
        canvas.drawText(
            "${dateFormat.format(Date())}  |  $operatorEmail  |  LGPD/GDPR Compliant",
            32f,
            58f,
            subPaint
        )

        var y = 112f
        fun nextPageIfNeeded(needed: Float = 24f) {
            if (y + needed > pageHeight - 40f) {
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 48f
            }
        }

        val completedReq = requests.count { it.status == "COMPLETED" }
        val urgentDeadlines = deadlines.count { it.status == "URGENT" || it.status == "OVERDUE" }
        val paidTotal = payments.filter { it.status == "PAID" }.sumOf { it.amountBrl }
        val pendingTotal = payments.filter { it.status != "PAID" && it.status != "CANCELLED" }.sumOf { it.amountBrl }

        canvas.drawText(strings.kpiSummary, 32f, y, sectionPaint)
        y += 18f
        canvas.drawText(
            "â€¢ ${strings.tabRequests}: ${requests.size} (${strings.statusCompleted}: $completedReq)",
            36f,
            y,
            bodyPaint
        )
        y += 15f
        canvas.drawText(
            "â€¢ ${strings.tabDeadlines}: ${deadlines.size} (${strings.urgentAlerts}: $urgentDeadlines)",
            36f,
            y,
            bodyPaint
        )
        y += 15f
        canvas.drawText(
            "â€¢ ${strings.navPayments}: ${brlFormat.format(paidTotal)} (${strings.paid}) | ${brlFormat.format(pendingTotal)} (${strings.pending})",
            36f,
            y,
            bodyPaint
        )
        y += 26f

        nextPageIfNeeded(40f)
        canvas.drawText(strings.tabRequests, 32f, y, sectionPaint)
        y += 16f
        requests.take(25).forEach { req ->
            nextPageIfNeeded()
            canvas.drawText(
                "[${req.status}] ${req.clientName} â€” ${req.title.take(45)} (${req.priority})",
                36f,
                y,
                bodyPaint
            )
            y += 14f
        }
        if (requests.isEmpty()) {
            canvas.drawText("â€”", 36f, y, mutedPaint)
            y += 14f
        }
        y += 14f

        nextPageIfNeeded(40f)
        canvas.drawText(strings.tabDeadlines, 32f, y, sectionPaint)
        y += 16f
        deadlines.take(25).forEach { td ->
            nextPageIfNeeded()
            val due = dateFormat.format(Date(td.dueDateEpochMs))
            canvas.drawText(
                "[${td.status}] ${td.obligationCode} â€¢ ${td.clientName} â€¢ $due â€¢ ${brlFormat.format(td.amountBrl)}",
                36f,
                y,
                bodyPaint
            )
            y += 14f
        }
        if (deadlines.isEmpty()) {
            canvas.drawText("â€”", 36f, y, mutedPaint)
            y += 14f
        }
        y += 14f

        nextPageIfNeeded(40f)
        canvas.drawText(strings.navPayments, 32f, y, sectionPaint)
        y += 16f
        payments.take(25).forEach { pay ->
            nextPageIfNeeded()
            canvas.drawText(
                "[${pay.status}] ${pay.clientName} â€¢ ${pay.method}/${pay.gatewayProvider} â€¢ ${brlFormat.format(pay.amountBrl)}",
                36f,
                y,
                bodyPaint
            )
            y += 14f
        }
        if (payments.isEmpty()) {
            canvas.drawText("â€”", 36f, y, mutedPaint)
            y += 14f
        }

        pdf.finishPage(page)
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
    }

    private fun writeCsvReport(
        file: File,
        strings: AppStrings,
        requests: List<ClientRequest>,
        deadlines: List<TaxDeadline>,
        payments: List<PaymentTransaction>
    ) {
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine("Section,Client,TitleOrCode,CategoryOrMethod,Status,AmountBRL,DueDate")
        requests.forEach { r ->
            sb.appendLine(
                csvRow(
                    strings.tabRequests,
                    r.clientName,
                    r.title,
                    "${r.category}/${r.taxRegime}",
                    r.status,
                    "0.00",
                    if (r.dueDateEpochMs > 0) dateFormat.format(Date(r.dueDateEpochMs)) else "-"
                )
            )
        }
        deadlines.forEach { d ->
            sb.appendLine(
                csvRow(
                    strings.tabDeadlines,
                    d.clientName,
                    d.obligationCode,
                    d.description,
                    d.status,
                    String.format(Locale.US, "%.2f", d.amountBrl),
                    dateFormat.format(Date(d.dueDateEpochMs))
                )
            )
        }
        payments.forEach { p ->
            sb.appendLine(
                csvRow(
                    strings.navPayments,
                    p.clientName,
                    p.description,
                    "${p.method}/${p.gatewayProvider}",
                    p.status,
                    String.format(Locale.US, "%.2f", p.amountBrl),
                    if (p.dueDateEpochMs > 0) dateFormat.format(Date(p.dueDateEpochMs)) else "-"
                )
            )
        }
        file.writeText(sb.toString(), Charsets.UTF_8)
    }

    private fun writeExcelXmlReport(
        file: File,
        strings: AppStrings,
        requests: List<ClientRequest>,
        deadlines: List<TaxDeadline>,
        payments: List<PaymentTransaction>
    ) {
        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0" encoding="UTF-8"?>""")
        sb.appendLine("""<?mso-application progid="Excel.Sheet"?>""")
        sb.appendLine("""<Workbook xmlns="urn:schemas-microsoft-com:office:spreadsheet" xmlns:ss="urn:schemas-microsoft-com:office:spreadsheet">""")
        sb.appendLine("""<Worksheet ss:Name="GConta_CRM"><Table>""")
        sb.appendLine(xmlRow(listOf("Type", "Client", "Title / Code", "Details", "Status", "Amount (BRL)", "Due Date")))
        requests.forEach { r ->
            sb.appendLine(
                xmlRow(
                    listOf(
                        strings.tabRequests,
                        r.clientName,
                        r.title,
                        "${r.category} (${r.taxRegime})",
                        r.status,
                        "0.00",
                        if (r.dueDateEpochMs > 0) dateFormat.format(Date(r.dueDateEpochMs)) else "-"
                    )
                )
            )
        }
        deadlines.forEach { d ->
            sb.appendLine(
                xmlRow(
                    listOf(
                        strings.tabDeadlines,
                        d.clientName,
                        d.obligationCode,
                        d.description,
                        d.status,
                        String.format(Locale.US, "%.2f", d.amountBrl),
                        dateFormat.format(Date(d.dueDateEpochMs))
                    )
                )
            )
        }
        payments.forEach { p ->
            sb.appendLine(
                xmlRow(
                    listOf(
                        strings.navPayments,
                        p.clientName,
                        p.description,
                        "${p.method} / ${p.gatewayProvider}",
                        p.status,
                        String.format(Locale.US, "%.2f", p.amountBrl),
                        if (p.dueDateEpochMs > 0) dateFormat.format(Date(p.dueDateEpochMs)) else "-"
                    )
                )
            )
        }
        sb.appendLine("""</Table></Worksheet></Workbook>""")
        file.writeText(sb.toString(), Charsets.UTF_8)
    }

    private fun csvRow(vararg cols: String): String =
        cols.joinToString(",") { "\"${it.replace("\"", "\"\"")}\"" }

    private fun xmlRow(cols: List<String>): String =
        "<Row>" + cols.joinToString("") {
            "<Cell><Data ss:Type=\"String\">${escapeXml(it)}</Data></Cell>"
        } + "</Row>"

    private fun escapeXml(s: String): String =
        s.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
}
