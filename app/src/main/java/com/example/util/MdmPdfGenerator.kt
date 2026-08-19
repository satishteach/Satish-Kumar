package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.MdmDailyLog
import com.example.data.model.SchoolProfile
import com.example.model.MonthlyMdmSummary
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar
import java.util.Locale

object MdmPdfGenerator {

    private fun getBitmapFromDrawable(
        context: Context,
        @DrawableRes drawableId: Int,
        widthPx: Int,
        heightPx: Int
    ): Bitmap? {
        return try {
            val drawable = ContextCompat.getDrawable(context, drawableId) ?: return null
            val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Generates a 2-page Official Jharkhand MDM Monthly Report PDF matching the state standard.
     */
    fun generateOfficialMdmPdf(
        context: Context,
        profile: SchoolProfile,
        summary: MonthlyMdmSummary,
        allMonthLogs: List<MdmDailyLog>
    ): File? {
        val pdfDocument = PdfDocument()

        val pageWidth = 595
        val pageHeight = 842

        // Load PM POSHAN Logo for Upper Right Corner only
        val logoPmPoshan = getBitmapFromDrawable(context, R.drawable.ic_logo_pm_poshan, 180, 180)

        // Refined Paint definitions with crisp font sizes to prevent line overlaps
        val textPaint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 6.8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        val boldPaint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 7.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val headerPaint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val subHeaderPaint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val linePaint = Paint().apply {
            color = Color.rgb(60, 60, 60)
            strokeWidth = 0.5f
            style = Paint.Style.STROKE
        }

        val boldLinePaint = Paint().apply {
            color = Color.BLACK
            strokeWidth = 1.0f
            style = Paint.Style.STROKE
        }

        val fillHeaderPaint = Paint().apply {
            color = Color.rgb(244, 244, 244)
            style = Paint.Style.FILL
        }

        val redTextPaint = Paint().apply {
            color = Color.rgb(180, 0, 0)
            isAntiAlias = true
            textSize = 7.0f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val blueTextPaint = Paint().apply {
            color = Color.rgb(0, 30, 140)
            isAntiAlias = true
            textSize = 6.8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        // ==========================================
        // PAGE 1: दैनिक प्रपत्र (Daily Register 1-31)
        // ==========================================
        val pageInfo1 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page1 = pdfDocument.startPage(pageInfo1)
        val canvas1: Canvas = page1.canvas

        drawPage1DailyRegister(
            canvas = canvas1,
            profile = profile,
            summary = summary,
            logs = allMonthLogs,
            logoPmPoshan = logoPmPoshan,
            textPaint = textPaint,
            boldPaint = boldPaint,
            headerPaint = headerPaint,
            subHeaderPaint = subHeaderPaint,
            linePaint = linePaint,
            boldLinePaint = boldLinePaint,
            fillHeaderPaint = fillHeaderPaint,
            redTextPaint = redTextPaint,
            blueTextPaint = blueTextPaint
        )

        pdfDocument.finishPage(page1)

        // ==========================================
        // PAGE 2: मासिक प्रपत्र (Monthly Summary MCR)
        // ==========================================
        val pageInfo2 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 2).create()
        val page2 = pdfDocument.startPage(pageInfo2)
        val canvas2: Canvas = page2.canvas

        drawPage2MonthlySummary(
            canvas = canvas2,
            profile = profile,
            summary = summary,
            logs = allMonthLogs,
            logoPmPoshan = logoPmPoshan,
            textPaint = textPaint,
            boldPaint = boldPaint,
            headerPaint = headerPaint,
            subHeaderPaint = subHeaderPaint,
            linePaint = linePaint,
            boldLinePaint = boldLinePaint,
            fillHeaderPaint = fillHeaderPaint,
            redTextPaint = redTextPaint,
            blueTextPaint = blueTextPaint
        )

        pdfDocument.finishPage(page2)

        // Save file to app cache and download directory
        val fileName = "MDM_MCR_${profile.udiseCode}_${summary.monthName.split(" ")[0]}_${summary.year}.pdf"
        val outputFile = File(context.cacheDir, fileName)

        return try {
            val fos = FileOutputStream(outputFile)
            pdfDocument.writeTo(fos)
            fos.close()
            pdfDocument.close()
            outputFile
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            null
        }
    }

    private fun drawPage1DailyRegister(
        canvas: Canvas,
        profile: SchoolProfile,
        summary: MonthlyMdmSummary,
        logs: List<MdmDailyLog>,
        logoPmPoshan: Bitmap?,
        textPaint: Paint,
        boldPaint: Paint,
        headerPaint: Paint,
        subHeaderPaint: Paint,
        linePaint: Paint,
        boldLinePaint: Paint,
        fillHeaderPaint: Paint,
        redTextPaint: Paint,
        blueTextPaint: Paint
    ) {
        val marginX = 18f
        val tableWidth = 595f - (marginX * 2)

        // Upper Right Corner PM POSHAN Logo
        if (logoPmPoshan != null) {
            val logoSize = 44f
            val logoX = marginX + tableWidth - logoSize
            val logoY = 4f
            canvas.drawBitmap(logoPmPoshan, null, RectF(logoX, logoY, logoX + logoSize, logoY + logoSize), null)
        }

        // Headers
        var curY = 18f
        boldPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("प्रखण्ड :- ${profile.block.uppercase()}, ${profile.district.split(" ")[0].uppercase()}", 595f / 2, curY, boldPaint)

        curY += 13f
        headerPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("मध्याह्न भोजन योजना दैनिक प्रपत्र वर्ष :- ${profile.financialYear} माह: ${summary.monthName.split(" ")[0]}", 595f / 2, curY, headerPaint)

        curY += 13f
        boldPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("विद्यालय का नाम :- ${profile.schoolName.uppercase()}", marginX, curY, boldPaint)

        curY += 6f
        val tableTop = curY

        // Table Column Widths (Sum = tableWidth = 559)
        val colW = floatArrayOf(24f, 42f, 36f, 42f, 44f, 46f, 54f, 42f, 44f, 46f, 139f)

        // Draw Outer Frame with expanded, comfortable row height
        val rowHeight = 16.0f
        val headerRow1H = 14f
        val headerRow2H = 14f
        val totalHeaderH = headerRow1H + headerRow2H
        val totalRows = 32 // 31 days + 1 total
        val tableBottom = tableTop + totalHeaderH + (totalRows * rowHeight)

        // Header Background
        canvas.drawRect(marginX, tableTop, marginX + tableWidth, tableTop + totalHeaderH, fillHeaderPaint)

        // Header Row 1 Text & Boxes
        boldPaint.textAlign = Paint.Align.CENTER
        textPaint.textAlign = Paint.Align.CENTER

        // Day
        canvas.drawText("दिन", marginX + colW[0] / 2, tableTop + totalHeaderH / 2 + 3.5f, boldPaint)

        // Header Category 1: लाभान्वित छात्र संख्या
        val cat1X = marginX + colW[0]
        val cat1W = colW[1] + colW[2] + colW[3]
        canvas.drawText("लाभान्वित छात्र संख्या", cat1X + cat1W / 2, tableTop + 9.5f, boldPaint)

        // Header Category 2: व्यय की गयी राशि
        val cat2X = cat1X + cat1W
        val cat2W = colW[4] + colW[5] + colW[6]
        canvas.drawText("व्यय की गयी राशि (₹)", cat2X + cat2W / 2, tableTop + 9.5f, boldPaint)

        // Header Category 3: व्यय की गयी खाद्यान्न
        val cat3X = cat2X + cat2W
        val cat3W = colW[7] + colW[8] + colW[9]
        canvas.drawText("व्यय खाद्यान्न (किग्रा)", cat3X + cat3W / 2, tableTop + 9.5f, boldPaint)

        // Header Category 4: मेनू / विवरण
        val cat4X = cat3X + cat3W
        val cat4W = colW[10]
        canvas.drawText("मेनू / विवरण", cat4X + cat4W / 2, tableTop + totalHeaderH / 2 + 3.5f, boldPaint)

        // Subheaders (Row 2)
        val subY = tableTop + headerRow1H + 9.5f
        var curColX = marginX + colW[0]

        canvas.drawText("बाल वाटिका", curColX + colW[1] / 2, subY, textPaint)
        curColX += colW[1]
        canvas.drawText("1 to 5", curColX + colW[2] / 2, subY, textPaint)
        curColX += colW[2]
        canvas.drawText("VI to VIII", curColX + colW[3] / 2, subY, textPaint)
        curColX += colW[3]

        canvas.drawText("बाल वाटिका", curColX + colW[4] / 2, subY, textPaint)
        curColX += colW[4]
        canvas.drawText("I to V", curColX + colW[5] / 2, subY, textPaint)
        curColX += colW[5]
        canvas.drawText("VI to VIII", curColX + colW[6] / 2, subY, textPaint)
        curColX += colW[6]

        canvas.drawText("बाल वाटिका", curColX + colW[7] / 2, subY, textPaint)
        curColX += colW[7]
        canvas.drawText("I to V", curColX + colW[8] / 2, subY, textPaint)
        curColX += colW[8]
        canvas.drawText("VI to VIII", curColX + colW[9] / 2, subY, textPaint)

        // Draw Days 1 to 31 Data
        val logMap = logs.associateBy { it.dayNumber }
        var sumBVStudents = 0
        var sumPStudents = 0
        var sumUPStudents = 0
        var sumCostBV = 0.0
        var sumCostP = 0.0
        var sumCostUP = 0.0
        var sumGrainBV = 0.0
        var sumGrainP = 0.0
        var sumGrainUP = 0.0

        for (day in 1..31) {
            val rowY = tableTop + totalHeaderH + ((day - 1) * rowHeight)
            val textY = rowY + 11.0f // Perfectly centered in 16f row
            val log = logMap[day]

            // Day Number
            boldPaint.textAlign = Paint.Align.CENTER
            canvas.drawText("$day", marginX + colW[0] / 2, textY, boldPaint)

            var colX = marginX + colW[0]

            if (log != null) {
                if (log.isHoliday) {
                    // Holiday row
                    textPaint.textAlign = Paint.Align.CENTER
                    canvas.drawText("0", colX + colW[1] / 2, textY, textPaint)
                    canvas.drawText("0", colX + colW[1] + colW[2] / 2, textY, textPaint)
                    canvas.drawText("0", colX + colW[1] + colW[2] + colW[3] / 2, textY, textPaint)

                    canvas.drawText("0.00", colX + cat1W + colW[4] / 2, textY, textPaint)
                    canvas.drawText("0.00", colX + cat1W + colW[4] + colW[5] / 2, textY, textPaint)
                    canvas.drawText("0.00", colX + cat1W + colW[4] + colW[5] + colW[6] / 2, textY, textPaint)

                    canvas.drawText("0.000", colX + cat1W + cat2W + colW[7] / 2, textY, textPaint)
                    canvas.drawText("0.000", colX + cat1W + cat2W + colW[7] + colW[8] / 2, textY, textPaint)
                    canvas.drawText("0.000", colX + cat1W + cat2W + colW[7] + colW[8] + colW[9] / 2, textY, textPaint)

                    blueTextPaint.textAlign = Paint.Align.CENTER
                    canvas.drawText(log.holidayReason.ifBlank { "रविवार" }, cat4X + cat4W / 2, textY, blueTextPaint)
                } else {
                    sumBVStudents += log.balvatikaAttendance
                    sumPStudents += log.primaryAttendance
                    sumUPStudents += log.upperPrimaryAttendance
                    sumCostBV += log.costBalvatika
                    sumCostP += log.costPrimary
                    sumCostUP += log.costUpperPrimary
                    sumGrainBV += log.grainBalvatikaKg
                    sumGrainP += log.grainPrimaryKg
                    sumGrainUP += log.grainUpperPrimaryKg

                    textPaint.textAlign = Paint.Align.CENTER
                    canvas.drawText(if (log.balvatikaAttendance > 0) "${log.balvatikaAttendance}" else "0", colX + colW[1] / 2, textY, textPaint)
                    colX += colW[1]
                    canvas.drawText(if (log.primaryAttendance > 0) "${log.primaryAttendance}" else "0", colX + colW[2] / 2, textY, textPaint)
                    colX += colW[2]
                    canvas.drawText(if (log.upperPrimaryAttendance > 0) "${log.upperPrimaryAttendance}" else "0", colX + colW[3] / 2, textY, textPaint)
                    colX += colW[3]

                    canvas.drawText(String.format(Locale.US, "%.2f", log.costBalvatika), colX + colW[4] / 2, textY, textPaint)
                    colX += colW[4]
                    canvas.drawText(String.format(Locale.US, "%.2f", log.costPrimary), colX + colW[5] / 2, textY, textPaint)
                    colX += colW[5]
                    canvas.drawText(String.format(Locale.US, "%.2f", log.costUpperPrimary), colX + colW[6] / 2, textY, textPaint)
                    colX += colW[6]

                    canvas.drawText(String.format(Locale.US, "%.3f", log.grainBalvatikaKg), colX + colW[7] / 2, textY, textPaint)
                    colX += colW[7]
                    canvas.drawText(String.format(Locale.US, "%.3f", log.grainPrimaryKg), colX + colW[8] / 2, textY, textPaint)
                    colX += colW[8]
                    canvas.drawText(String.format(Locale.US, "%.3f", log.grainUpperPrimaryKg), colX + colW[9] / 2, textY, textPaint)
                    colX += colW[9]

                    blueTextPaint.textAlign = Paint.Align.CENTER
                    canvas.drawText(log.menuServed, colX + colW[10] / 2, textY, blueTextPaint)
                }
            } else {
                // Empty / Default Row (e.g. Sunday or unserved)
                val cal = Calendar.getInstance().apply { set(Calendar.DAY_OF_MONTH, day) }
                val isSunday = cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
                textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("0", colX + colW[1] / 2, textY, textPaint)
                canvas.drawText("0", colX + colW[1] + colW[2] / 2, textY, textPaint)
                canvas.drawText("0", colX + colW[1] + colW[2] + colW[3] / 2, textY, textPaint)

                canvas.drawText("0.00", colX + cat1W + colW[4] / 2, textY, textPaint)
                canvas.drawText("0.00", colX + cat1W + colW[4] + colW[5] / 2, textY, textPaint)
                canvas.drawText("0.00", colX + cat1W + colW[4] + colW[5] + colW[6] / 2, textY, textPaint)

                canvas.drawText("0.000", colX + cat1W + cat2W + colW[7] / 2, textY, textPaint)
                canvas.drawText("0.000", colX + cat1W + cat2W + colW[7] + colW[8] / 2, textY, textPaint)
                canvas.drawText("0.000", colX + cat1W + cat2W + colW[7] + colW[8] + colW[9] / 2, textY, textPaint)

                blueTextPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(if (isSunday) "रविवार" else "दाल,भात,सब्जी", cat4X + cat4W / 2, textY, blueTextPaint)
            }

            // Row dividing horizontal line
            canvas.drawLine(marginX, rowY + rowHeight, marginX + tableWidth, rowY + rowHeight, linePaint)
        }

        // Total Row (Row 32)
        val totalRowY = tableTop + totalHeaderH + (31 * rowHeight)
        val totalTextY = totalRowY + 11.0f
        canvas.drawRect(marginX, totalRowY, marginX + tableWidth, totalRowY + rowHeight, fillHeaderPaint)

        redTextPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("कुल", marginX + colW[0] / 2, totalTextY, redTextPaint)

        var totalColX = marginX + colW[0]
        canvas.drawText(if (sumBVStudents > 0) "$sumBVStudents" else "0", totalColX + colW[1] / 2, totalTextY, redTextPaint)
        totalColX += colW[1]
        canvas.drawText("$sumPStudents", totalColX + colW[2] / 2, totalTextY, redTextPaint)
        totalColX += colW[2]
        canvas.drawText("$sumUPStudents", totalColX + colW[3] / 2, totalTextY, redTextPaint)
        totalColX += colW[3]

        canvas.drawText(String.format(Locale.US, "%.2f", sumCostBV), totalColX + colW[4] / 2, totalTextY, redTextPaint)
        totalColX += colW[4]
        canvas.drawText(String.format(Locale.US, "%.2f", sumCostP), totalColX + colW[5] / 2, totalTextY, redTextPaint)
        totalColX += colW[5]
        canvas.drawText(String.format(Locale.US, "%.2f", sumCostUP), totalColX + colW[6] / 2, totalTextY, redTextPaint)
        totalColX += colW[6]

        canvas.drawText(String.format(Locale.US, "%.3f", sumGrainBV), totalColX + colW[7] / 2, totalTextY, redTextPaint)
        totalColX += colW[7]
        canvas.drawText(String.format(Locale.US, "%.3f", sumGrainP), totalColX + colW[8] / 2, totalTextY, redTextPaint)
        totalColX += colW[8]
        canvas.drawText(String.format(Locale.US, "%.3f", sumGrainUP), totalColX + colW[9] / 2, totalTextY, redTextPaint)

        // Draw Table Grid Lines
        canvas.drawLine(marginX, tableTop + headerRow1H, marginX + tableWidth, tableTop + headerRow1H, linePaint)
        canvas.drawLine(marginX, tableTop + totalHeaderH, marginX + tableWidth, tableTop + totalHeaderH, boldLinePaint)
        canvas.drawLine(marginX, tableBottom, marginX + tableWidth, tableBottom, boldLinePaint)

        // Vertical lines
        var vLineX = marginX
        canvas.drawLine(vLineX, tableTop, vLineX, tableBottom, boldLinePaint) // Left border
        vLineX += colW[0]
        canvas.drawLine(vLineX, tableTop, vLineX, tableBottom, linePaint) // After Day

        // Sub lines in Category 1
        vLineX += colW[1]
        canvas.drawLine(vLineX, tableTop + headerRow1H, vLineX, tableBottom, linePaint)
        vLineX += colW[2]
        canvas.drawLine(vLineX, tableTop + headerRow1H, vLineX, tableBottom, linePaint)
        vLineX += colW[3]
        canvas.drawLine(vLineX, tableTop, vLineX, tableBottom, boldLinePaint) // Category 1 border

        // Sub lines in Category 2
        vLineX += colW[4]
        canvas.drawLine(vLineX, tableTop + headerRow1H, vLineX, tableBottom, linePaint)
        vLineX += colW[5]
        canvas.drawLine(vLineX, tableTop + headerRow1H, vLineX, tableBottom, linePaint)
        vLineX += colW[6]
        canvas.drawLine(vLineX, tableTop, vLineX, tableBottom, boldLinePaint) // Category 2 border

        // Sub lines in Category 3
        vLineX += colW[7]
        canvas.drawLine(vLineX, tableTop + headerRow1H, vLineX, tableBottom, linePaint)
        vLineX += colW[8]
        canvas.drawLine(vLineX, tableTop + headerRow1H, vLineX, tableBottom, linePaint)
        vLineX += colW[9]
        canvas.drawLine(vLineX, tableTop, vLineX, tableBottom, boldLinePaint) // Category 3 border

        // Right border
        canvas.drawLine(marginX + tableWidth, tableTop, marginX + tableWidth, tableBottom, boldLinePaint)

        // Note below table
        var bottomY = tableBottom + 10f
        boldPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("नोट :- अधूरा भरा हुआ प्रपत्र मान्य नहीं होगा।", marginX, bottomY, boldPaint)

        // Inspection Table
        bottomY += 9f
        canvas.drawText("◆ विद्यालय में किये गये निरीक्षण एवं भ्रमण का विवरण :-", marginX, bottomY, boldPaint)

        bottomY += 4f
        val insTop = bottomY
        val insHeight = 28f
        val insColW = floatArrayOf(80f, 85f, 75f, 75f, 75f, 85f, 84f)

        canvas.drawRect(marginX, insTop, marginX + tableWidth, insTop + insHeight, linePaint)
        canvas.drawLine(marginX, insTop + 14f, marginX + tableWidth, insTop + 14f, linePaint)

        textPaint.textAlign = Paint.Align.CENTER
        var insX = marginX
        val insTitles = arrayOf("प्रबंध समिति", "प्र०शि०/प्र०अधिकारी", "प्र०का०पदा०", "प्र०सं०सेवी", "सं०सं०सेवी", "अन्य क०/पदा०", "कुल")
        for (i in insTitles.indices) {
            canvas.drawText(insTitles[i], insX + insColW[i] / 2, insTop + 10.0f, textPaint)
            if (i > 0) canvas.drawLine(insX, insTop, insX, insTop + insHeight, linePaint)
            insX += insColW[i]
        }

        // Signatures at footer
        bottomY = insTop + insHeight + 42f
        boldPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("स०वि०म० समिति के अध्यक्ष का हस्ताक्षर एवं मुहर", marginX + 10f, bottomY, boldPaint)

        boldPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("संख्या०म० समिति के संयोजिका / प्र०अ० का हस्ताक्षर", marginX + tableWidth - 10f, bottomY, boldPaint)
    }

    private fun drawPage2MonthlySummary(
        canvas: Canvas,
        profile: SchoolProfile,
        summary: MonthlyMdmSummary,
        logs: List<MdmDailyLog>,
        logoPmPoshan: Bitmap?,
        textPaint: Paint,
        boldPaint: Paint,
        headerPaint: Paint,
        subHeaderPaint: Paint,
        linePaint: Paint,
        boldLinePaint: Paint,
        fillHeaderPaint: Paint,
        redTextPaint: Paint,
        blueTextPaint: Paint
    ) {
        val marginX = 18f
        val tableWidth = 595f - (marginX * 2)

        // Draw PM POSHAN Logo at Upper Right Corner
        if (logoPmPoshan != null) {
            val logoSize = 46f
            val logoX = marginX + tableWidth - logoSize
            val logoY = 4f
            canvas.drawBitmap(logoPmPoshan, null, RectF(logoX, logoY, logoX + logoSize, logoY + logoSize), null)
        }

        // Header Block
        var curY = 18f
        boldPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("प्रखण्ड:- ${profile.block.uppercase()} ${profile.district.split(" ")[0].uppercase()}", 595f / 2, curY, boldPaint)

        curY += 13f
        headerPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("मध्याह्न भोजन योजना मासिक प्रपत्र,वर्ष :- ${profile.financialYear}", 595f / 2, curY, headerPaint)
        canvas.drawLine(150f, curY + 2f, 445f, curY + 2f, boldLinePaint)

        curY += 13f
        val infoBoxTop = curY
        val infoBoxH = 46f
        val rowH_info = infoBoxH / 3f

        canvas.drawRect(marginX, infoBoxTop, marginX + tableWidth, infoBoxTop + infoBoxH, boldLinePaint)
        canvas.drawLine(marginX, infoBoxTop + rowH_info, marginX + tableWidth, infoBoxTop + rowH_info, linePaint)
        canvas.drawLine(marginX, infoBoxTop + (2 * rowH_info), marginX + tableWidth, infoBoxTop + (2 * rowH_info), linePaint)
        canvas.drawLine(marginX + 280f, infoBoxTop, marginX + 280f, infoBoxTop + infoBoxH, linePaint)

        boldPaint.textAlign = Paint.Align.LEFT
        blueTextPaint.textAlign = Paint.Align.LEFT

        // Row 1
        canvas.drawText("विद्यालय का नाम :- ", marginX + 6f, infoBoxTop + 10.5f, boldPaint)
        val sName = if (profile.schoolName.length > 28) profile.schoolName.take(26) + ".." else profile.schoolName
        canvas.drawText(sName.uppercase(), marginX + 80f, infoBoxTop + 10.5f, blueTextPaint)
        canvas.drawText("माह का नाम :- ", marginX + 286f, infoBoxTop + 10.5f, boldPaint)
        canvas.drawText(summary.monthName.split(" ")[0], marginX + 346f, infoBoxTop + 10.5f, blueTextPaint)

        // Row 2
        canvas.drawText("संकुल का नाम :- ", marginX + 6f, infoBoxTop + rowH_info + 10.5f, boldPaint)
        canvas.drawText(profile.sankulName.uppercase(), marginX + 75f, infoBoxTop + rowH_info + 10.5f, blueTextPaint)
        canvas.drawText("विद्यालय क्रमांक :- ", marginX + 286f, infoBoxTop + rowH_info + 10.5f, boldPaint)
        canvas.drawText(profile.udiseCode, marginX + 356f, infoBoxTop + rowH_info + 10.5f, blueTextPaint)

        // Row 3
        canvas.drawText("पंचायत का नाम :- ", marginX + 6f, infoBoxTop + (2 * rowH_info) + 10.5f, boldPaint)
        canvas.drawText(profile.panchayat.uppercase(), marginX + 78f, infoBoxTop + (2 * rowH_info) + 10.5f, blueTextPaint)
        canvas.drawText("गाँव का नाम :- ", marginX + 286f, infoBoxTop + (2 * rowH_info) + 10.5f, boldPaint)
        canvas.drawText(profile.village.uppercase(), marginX + 344f, infoBoxTop + (2 * rowH_info) + 10.5f, blueTextPaint)

        curY = infoBoxTop + infoBoxH + 9f

        // Table 1: विवरणी (General Summary Matrix)
        val t1Top = curY
        val t1RowH = 15.0f
        val t1ColW = floatArrayOf(330f, 75f, 75f, 79f)

        val t1Rows = arrayOf(
            "माह में कुल संचालन दिवसों की संख्या :-",
            "माह में कुल कितने दिन मध्याह्न भोजन चलाया गया :-",
            "विद्यालय में कुल छात्रों की संख्या :-",
            "Total Meals Served(प्लेट में) कुल लाभान्वित छात्र संख्या :-",
            "माह में कुल कितने दिन अंडा/फल बच्चों को खिलाया गया :-",
            "Total Egg Served(पिस में) कुल लाभान्वित छात्र संख्या :-",
            "माह में कुल कितने दिन रागी/मडुआ बच्चों को खिलाया गया :-",
            "Total Ragi/Madua Served(पिस मे) कुल लाभान्वित छात्र संख्या :-"
        )

        val servingDays = summary.totalServingDays
        val eggDays = logs.count { it.eggsDistributed > 0 }
        val totalEggP = logs.sumOf { if (it.eggsDistributed > 0) it.primaryAttendance else 0 }
        val totalEggUP = logs.sumOf { if (it.eggsDistributed > 0) it.upperPrimaryAttendance else 0 }

        val t1Values = arrayOf(
            arrayOf("0", "$servingDays", "$servingDays"),
            arrayOf("0", "$servingDays", "$servingDays"),
            arrayOf("${profile.enrolledBalvatika}", "${profile.enrolledPrimary}", "${profile.enrolledUpperPrimary}"),
            arrayOf("0", "${summary.totalPrimaryMeals}", "${summary.totalUpperPrimaryMeals}"),
            arrayOf("0", "$eggDays", "$eggDays"),
            arrayOf("0", "$totalEggP", "$totalEggUP"),
            arrayOf("0", "0", "0"),
            arrayOf("0", "0", "0")
        )

        // Draw Table 1 Header
        canvas.drawRect(marginX, t1Top, marginX + tableWidth, t1Top + t1RowH, fillHeaderPaint)
        boldPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("विवरण", marginX + t1ColW[0] / 2, t1Top + 10.5f, boldPaint)
        canvas.drawText("बाल वाटिका", marginX + t1ColW[0] + t1ColW[1] / 2, t1Top + 10.5f, boldPaint)
        canvas.drawText("1 से 5", marginX + t1ColW[0] + t1ColW[1] + t1ColW[2] / 2, t1Top + 10.5f, boldPaint)
        canvas.drawText("6 से 8", marginX + t1ColW[0] + t1ColW[1] + t1ColW[2] + t1ColW[3] / 2, t1Top + 10.5f, boldPaint)

        // Draw Table 1 Content
        for (i in t1Rows.indices) {
            val rY = t1Top + ((i + 1) * t1RowH)
            boldPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(t1Rows[i], marginX + 6f, rY + 10.5f, boldPaint)

            blueTextPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(t1Values[i][0], marginX + t1ColW[0] + t1ColW[1] / 2, rY + 10.5f, blueTextPaint)
            canvas.drawText(t1Values[i][1], marginX + t1ColW[0] + t1ColW[1] + t1ColW[2] / 2, rY + 10.5f, blueTextPaint)
            canvas.drawText(t1Values[i][2], marginX + t1ColW[0] + t1ColW[1] + t1ColW[2] + t1ColW[3] / 2, rY + 10.5f, blueTextPaint)

            canvas.drawLine(marginX, rY + t1RowH, marginX + tableWidth, rY + t1RowH, linePaint)
        }

        // Table 1 Grid lines
        val t1Bottom = t1Top + (9 * t1RowH)
        canvas.drawRect(marginX, t1Top, marginX + tableWidth, t1Bottom, boldLinePaint)
        var t1X = marginX + t1ColW[0]
        canvas.drawLine(t1X, t1Top, t1X, t1Bottom, linePaint)
        t1X += t1ColW[1]
        canvas.drawLine(t1X, t1Top, t1X, t1Bottom, linePaint)
        t1X += t1ColW[2]
        canvas.drawLine(t1X, t1Top, t1X, t1Bottom, linePaint)

        curY = t1Bottom + 7f

        // Table 2: राशि उपयोगिता रू० में
        curY = drawFinancialUtilTable(
            canvas = canvas,
            title = "◆ राशि उपयोगिता रू० में ।",
            startY = curY,
            marginX = marginX,
            tableWidth = tableWidth,
            rowLabels = arrayOf("बाल वाटिका(6.78रू०)", "1 से 5(6.78रू०)", "6 से 8(10.17रू०)", "कुल:-"),
            prevBalances = doubleArrayOf(profile.prevBalanceCostBalvatika, profile.prevBalanceCostPrimary, profile.prevBalanceCostUpperPrimary),
            received = doubleArrayOf(profile.receivedCostBalvatika, profile.receivedCostPrimary, profile.receivedCostUpperPrimary),
            spent = doubleArrayOf(0.0, summary.totalCookingCostPrimary, summary.totalCookingCostUpperPrimary),
            isDecimal2 = true,
            boldPaint = boldPaint,
            textPaint = textPaint,
            blueTextPaint = blueTextPaint,
            redTextPaint = redTextPaint,
            linePaint = linePaint,
            boldLinePaint = boldLinePaint,
            fillHeaderPaint = fillHeaderPaint
        )

        // Table 3: खाद्यान्न उपयोगिता कि०ग्रा० में
        curY = drawFinancialUtilTable(
            canvas = canvas,
            title = "◆ खाद्यान्न उपयोगिता कि०ग्रा० में ।",
            startY = curY + 6f,
            marginX = marginX,
            tableWidth = tableWidth,
            rowLabels = arrayOf("बाल वाटिका(100ग्राम)", "1 से 5(100ग्राम)", "6 से 8(150ग्राम)", "कुल:-"),
            prevBalances = doubleArrayOf(profile.prevBalanceGrainBalvatika, profile.prevBalanceGrainPrimary, profile.prevBalanceGrainUpperPrimary),
            received = doubleArrayOf(profile.receivedGrainBalvatika, profile.receivedGrainPrimary, profile.receivedGrainUpperPrimary),
            spent = doubleArrayOf(0.0, summary.totalRicePrimaryKg, summary.totalRiceUpperPrimaryKg),
            isDecimal2 = false,
            boldPaint = boldPaint,
            textPaint = textPaint,
            blueTextPaint = blueTextPaint,
            redTextPaint = redTextPaint,
            linePaint = linePaint,
            boldLinePaint = boldLinePaint,
            fillHeaderPaint = fillHeaderPaint
        )

        // Table 4: अंडा फल उपयोगिता रू० में
        val eggSpentP = totalEggP * 6.00
        val eggSpentUP = totalEggUP * 6.00
        curY = drawFinancialUtilTable(
            canvas = canvas,
            title = "◆ अंडा फल उपयोगिता रू० में ।",
            startY = curY + 6f,
            marginX = marginX,
            tableWidth = tableWidth,
            rowLabels = arrayOf("बाल वाटिका(6.00रू०)", "1 से 5(6.00रू०)", "6 से 8(6.00रू०)", "कुल:-"),
            prevBalances = doubleArrayOf(profile.prevBalanceEggBalvatika, profile.prevBalanceEggPrimary, profile.prevBalanceEggUpperPrimary),
            received = doubleArrayOf(profile.receivedEggBalvatika, profile.receivedEggPrimary, profile.receivedEggUpperPrimary),
            spent = doubleArrayOf(0.0, eggSpentP, eggSpentUP),
            isDecimal2 = true,
            boldPaint = boldPaint,
            textPaint = textPaint,
            blueTextPaint = blueTextPaint,
            redTextPaint = redTextPaint,
            linePaint = linePaint,
            boldLinePaint = boldLinePaint,
            fillHeaderPaint = fillHeaderPaint
        )

        // Table 5: रागी / मडुआ उपयोगिता रू० में
        curY = drawFinancialUtilTable(
            canvas = canvas,
            title = "◆ रागी/मडुआ उपयोगिता रू० में ।",
            startY = curY + 6f,
            marginX = marginX,
            tableWidth = tableWidth,
            rowLabels = arrayOf("बाल वाटिका(4.15रू०)", "1 से 5(4.15रू०)", "6 से 8(4.15रू०)", "कुल:-"),
            prevBalances = doubleArrayOf(profile.prevBalanceRagiBalvatika, profile.prevBalanceRagiPrimary, profile.prevBalanceRagiUpperPrimary),
            received = doubleArrayOf(profile.receivedRagiBalvatika, profile.receivedRagiPrimary, profile.receivedRagiUpperPrimary),
            spent = doubleArrayOf(0.0, 0.0, 0.0),
            isDecimal2 = true,
            boldPaint = boldPaint,
            textPaint = textPaint,
            blueTextPaint = blueTextPaint,
            redTextPaint = redTextPaint,
            linePaint = linePaint,
            boldLinePaint = boldLinePaint,
            fillHeaderPaint = fillHeaderPaint
        )

        // Table 6: रसोइया-सह-सहायिका का अनुपस्थिति विवरण
        curY += 6f
        boldPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("रसोइया-सह-सहायिका का अनुपस्थिति विवरण :-", marginX, curY, boldPaint)

        curY += 3f
        val cookTop = curY
        val cookRowH = 13.0f
        val cookColW = floatArrayOf(35f, 175f, 75f, 110f, 105f, 59f)

        // Header
        canvas.drawRect(marginX, cookTop, marginX + tableWidth, cookTop + cookRowH, fillHeaderPaint)
        boldPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("क्र०सं०", marginX + cookColW[0] / 2, cookTop + 9.5f, boldPaint)
        canvas.drawText("रसोइया का नाम", marginX + cookColW[0] + cookColW[1] / 2, cookTop + 9.5f, boldPaint)
        canvas.drawText("कार्य दिवस", marginX + cookColW[0] + cookColW[1] + cookColW[2] / 2, cookTop + 9.5f, boldPaint)
        canvas.drawText("उपस्थित दिनों की संख्या", marginX + cookColW[0] + cookColW[1] + cookColW[2] + cookColW[3] / 2, cookTop + 9.5f, boldPaint)
        canvas.drawText("अनुपस्थित दिनों की संख्या", marginX + cookColW[0] + cookColW[1] + cookColW[2] + cookColW[3] + cookColW[4] / 2, cookTop + 9.5f, boldPaint)
        canvas.drawText("अभ्युक्ति", marginX + cookColW[0] + cookColW[1] + cookColW[2] + cookColW[3] + cookColW[4] + cookColW[5] / 2, cookTop + 9.5f, boldPaint)

        val cooks = profile.cookList
        for (i in 0..5) {
            val cRowY = cookTop + ((i + 1) * cookRowH)
            val cName = cooks.getOrNull(i) ?: ""
            boldPaint.textAlign = Paint.Align.CENTER
            canvas.drawText("${i + 1}", marginX + cookColW[0] / 2, cRowY + 9.5f, boldPaint)

            blueTextPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(cName, marginX + cookColW[0] + cookColW[1] / 2, cRowY + 9.5f, blueTextPaint)

            if (cName.isNotBlank()) {
                canvas.drawText("$servingDays", marginX + cookColW[0] + cookColW[1] + cookColW[2] / 2, cRowY + 9.5f, blueTextPaint)
                canvas.drawText("$servingDays", marginX + cookColW[0] + cookColW[1] + cookColW[2] + cookColW[3] / 2, cRowY + 9.5f, blueTextPaint)
                canvas.drawText("0", marginX + cookColW[0] + cookColW[1] + cookColW[2] + cookColW[3] + cookColW[4] / 2, cRowY + 9.5f, blueTextPaint)
            }
            canvas.drawLine(marginX, cRowY + cookRowH, marginX + tableWidth, cRowY + cookRowH, linePaint)
        }

        val cookBottom = cookTop + (7 * cookRowH)
        canvas.drawRect(marginX, cookTop, marginX + tableWidth, cookBottom, boldLinePaint)
        var cX = marginX + cookColW[0]
        for (w in cookColW.drop(1).dropLast(1)) {
            canvas.drawLine(cX, cookTop, cX, cookBottom, linePaint)
            cX += w
        }
        canvas.drawLine(cX, cookTop, cX, cookBottom, linePaint)

        // Signatures Block on Page 2 (Fills the page properly, removes bottom empty margin)
        curY = cookBottom + 32f
        boldPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("प्रधानाध्यापक / प्रभारी का हस्ताक्षर एवं मुहर", marginX + 6f, curY, boldPaint)

        boldPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("प्रखंड साधन सेवी (BPO) का हस्ताक्षर", 595f / 2, curY, boldPaint)

        boldPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("स०वि०म० समिति के अध्यक्ष का हस्ताक्षर", marginX + tableWidth - 6f, curY, boldPaint)

        // Footer Note
        curY += 20f
        val notePaint = Paint().apply {
            color = Color.rgb(60, 60, 60)
            isAntiAlias = true
            textSize = 6.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText("नोट :- MDM का मासिक रिपोर्ट माह के 1 से 3 तारीख तक अनिवार्य रूप से प्रखंड कार्यालय में जमा कराये अन्यथा रिपोर्ट जिला कार्यालय को समर्पित कर दिया जाएगा", marginX, curY, notePaint)
        canvas.drawText("एवं बिना पूर्व सूचना/अनुमति के आपके द्वारा चलाये गये अतिरिक्त (राशि एवं चावल) का सामंजन नहीं किया जाएगा।", marginX, curY + 8f, notePaint)
    }

    private fun drawFinancialUtilTable(
        canvas: Canvas,
        title: String,
        startY: Float,
        marginX: Float,
        tableWidth: Float,
        rowLabels: Array<String>,
        prevBalances: DoubleArray,
        received: DoubleArray,
        spent: DoubleArray,
        isDecimal2: Boolean,
        boldPaint: Paint,
        textPaint: Paint,
        blueTextPaint: Paint,
        redTextPaint: Paint,
        linePaint: Paint,
        boldLinePaint: Paint,
        fillHeaderPaint: Paint
    ): Float {
        boldPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(title, marginX, startY, boldPaint)

        val tableTop = startY + 3.5f
        val rowH = 13.0f
        val colW = floatArrayOf(125f, 108f, 108f, 108f, 110f)

        // Header row
        canvas.drawRect(marginX, tableTop, marginX + tableWidth, tableTop + rowH, fillHeaderPaint)
        boldPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("वर्ग", marginX + colW[0] / 2, tableTop + 9.5f, boldPaint)
        canvas.drawText("पूर्व माह का शेष", marginX + colW[0] + colW[1] / 2, tableTop + 9.5f, boldPaint)
        canvas.drawText("वर्तमान माह में प्राप्त", marginX + colW[0] + colW[1] + colW[2] / 2, tableTop + 9.5f, boldPaint)
        canvas.drawText("वर्तमान माह में व्यय", marginX + colW[0] + colW[1] + colW[2] + colW[3] / 2, tableTop + 9.5f, boldPaint)
        canvas.drawText("माह के अंत में शेष", marginX + colW[0] + colW[1] + colW[2] + colW[3] + colW[4] / 2, tableTop + 9.5f, boldPaint)

        var totalPrev = 0.0
        var totalRecv = 0.0
        var totalSpent = 0.0

        for (i in 0..2) {
            val rY = tableTop + ((i + 1) * rowH)
            val prev = prevBalances[i]
            val recv = received[i]
            val sp = spent[i]
            val closing = prev + recv - sp

            totalPrev += prev
            totalRecv += recv
            totalSpent += sp

            boldPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(rowLabels[i], marginX + colW[0] / 2, rY + 9.5f, boldPaint)

            blueTextPaint.textAlign = Paint.Align.CENTER
            val fmt = if (isDecimal2) "%.2f" else "%.3f"
            canvas.drawText(String.format(Locale.US, fmt, prev), marginX + colW[0] + colW[1] / 2, rY + 9.5f, blueTextPaint)
            canvas.drawText(String.format(Locale.US, fmt, recv), marginX + colW[0] + colW[1] + colW[2] / 2, rY + 9.5f, blueTextPaint)
            canvas.drawText(String.format(Locale.US, fmt, sp), marginX + colW[0] + colW[1] + colW[2] + colW[3] / 2, rY + 9.5f, blueTextPaint)
            canvas.drawText(String.format(Locale.US, fmt, closing), marginX + colW[0] + colW[1] + colW[2] + colW[3] + colW[4] / 2, rY + 9.5f, blueTextPaint)

            canvas.drawLine(marginX, rY + rowH, marginX + tableWidth, rY + rowH, linePaint)
        }

        // Total row
        val totY = tableTop + (4 * rowH)
        val totClosing = totalPrev + totalRecv - totalSpent
        redTextPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(rowLabels[3], marginX + colW[0] / 2, totY + 9.5f, redTextPaint)
        val fmt = if (isDecimal2) "%.2f" else "%.3f"
        canvas.drawText(String.format(Locale.US, fmt, totalPrev), marginX + colW[0] + colW[1] / 2, totY + 9.5f, redTextPaint)
        canvas.drawText(String.format(Locale.US, fmt, totalRecv), marginX + colW[0] + colW[1] + colW[2] / 2, totY + 9.5f, redTextPaint)
        canvas.drawText(String.format(Locale.US, fmt, totalSpent), marginX + colW[0] + colW[1] + colW[2] + colW[3] / 2, totY + 9.5f, redTextPaint)
        canvas.drawText(String.format(Locale.US, fmt, totClosing), marginX + colW[0] + colW[1] + colW[2] + colW[3] + colW[4] / 2, totY + 9.5f, redTextPaint)

        // Borders
        val tableBottom = tableTop + (5 * rowH)
        canvas.drawRect(marginX, tableTop, marginX + tableWidth, tableBottom, boldLinePaint)
        var curX = marginX + colW[0]
        for (w in colW.drop(1).dropLast(1)) {
            canvas.drawLine(curX, tableTop, curX, tableBottom, linePaint)
            curX += w
        }
        canvas.drawLine(curX, tableTop, curX, tableBottom, linePaint)

        return tableBottom
    }

    /**
     * Opens or shares the generated PDF with external apps (WhatsApp, PDF Readers)
     */
    fun sharePdfFile(context: Context, file: File, title: String) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "PDF रिपोर्ट शेयर / डाउनलोड करें"))
        } catch (e: Exception) {
            Toast.makeText(context, "PDF साझा करने में त्रुटि: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * View PDF in standard system PDF viewer
     */
    fun viewPdfFile(context: Context, file: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
            }
            context.startActivity(viewIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "PDF खोलने के लिए कोई ऐप नहीं मिला: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
