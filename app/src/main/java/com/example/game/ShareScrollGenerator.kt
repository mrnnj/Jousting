package com.example.game

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/**
 * Generates a high-resolution medieval "Scroll of Victory" PNG and opens the system share sheet.
 */
object ShareScrollGenerator {
    fun shareVictoryScroll(context: Context, state: JoustState) {
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)

        // Antique parchment background
        c.drawColor(Color.parseColor("#F7F0E1"))

        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B8860B")
            style = Paint.Style.STROKE
            strokeWidth = 10f
        }
        val crimsonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8E1B24")
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        c.drawRoundRect(RectF(42f, 42f, w - 42f, h - 42f), 28f, 28f, goldPaint)
        c.drawRoundRect(RectF(62f, 62f, w - 62f, h - 62f), 20f, 20f, crimsonPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8E1B24")
            textSize = 68f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5F5145")
            textSize = 30f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B8860B")
            textSize = 32f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#261D17")
            textSize = 36f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8E1B24")
            textSize = 96f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        c.drawText("TO CRY A JOUST", w / 2f, 180f, titlePaint)
        c.drawText("Royal Chronicle of the Lists", w / 2f, 232f, subPaint)

        val bannerText = when (state.result?.reason) {
            FinishReason.UNHORSED -> "VICTORY BY UNHORSING"
            FinishReason.DOUBLE_UNHORSED -> "DOUBLE UNHORSING"
            FinishReason.DISQUALIFIED -> "VICTORY BY DISQUALIFICATION"
            FinishReason.HONORABLE_DRAW -> "HONORABLE DRAW"
            FinishReason.TIE_BREAKER_BRUISES -> "VICTORY BY BRUISES"
            else -> "MATCH CONCLUDED"
        }
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#8E1B24") }
        c.drawRoundRect(RectF(170f, 290f, w - 170f, 368f), 40f, 40f, pillPaint)
        val pillText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFF6E4")
            textSize = 34f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        c.drawText(bannerText, w / 2f, 342f, pillText)

        // Draw heraldic shields for A & B
        drawScrollShield(c, w * 0.28f, 520f, 110f, heraldryHex(state.riderA.profile.heraldry))
        drawScrollShield(c, w * 0.72f, 520f, 110f, heraldryHex(state.riderB.profile.heraldry))

        c.drawText("VS", w / 2f, 540f, labelPaint)

        c.drawText(state.riderA.profile.name, w * 0.28f, 700f, bodyPaint)
        c.drawText(state.riderB.profile.name, w * 0.72f, 700f, bodyPaint)

        c.drawText("${state.riderA.score}", w * 0.28f, 825f, scorePaint)
        c.drawText("${state.riderB.score}", w * 0.72f, 825f, scorePaint)

        c.drawText(
            "Broken Lances: ${state.riderA.brokenLances}  ·  ${state.riderB.brokenLances}",
            w / 2f, 945f, bodyPaint,
        )
        c.drawText(
            "Bruises Dealt: ${state.riderA.bruisesInflicted}  ·  ${state.riderB.bruisesInflicted}",
            w / 2f, 1005f, bodyPaint,
        )

        val summary = state.result?.summaryText.orEmpty()
        c.drawText(summary.take(54), w / 2f, 1110f, subPaint)
        if (summary.length > 54) {
            c.drawText(summary.drop(54).take(54), w / 2f, 1152f, subPaint)
        }

        c.drawText("Original Tabletop Rules v2.0 · Crookedhead Games", w / 2f, 1255f, subPaint)

        val dir = File(context.cacheDir, "scrolls").apply { mkdirs() }
        val file = File(dir, "victory_scroll_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bmp.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "To Cry a Joust: ${state.riderA.profile.name} (${state.riderA.score}) vs ${state.riderB.profile.name} (${state.riderB.score}) — $bannerText!",
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Victory Scroll"))
    }

    private fun drawScrollShield(c: Canvas, cx: Float, cy: Float, size: Float, hex: String) {
        val left = cx - size / 2f
        val top = cy - size / 2f
        val path = Path().apply {
            moveTo(left, top)
            lineTo(left + size, top)
            lineTo(left + size, top + size * 0.56f)
            quadTo(left + size, top + size * 0.88f, cx, top + size * 1.1f)
            quadTo(left, top + size * 0.88f, left, top + size * 0.56f)
            close()
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor(hex) }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E5B94C")
            style = Paint.Style.STROKE
            strokeWidth = 7f
        }
        c.drawPath(path, fill)
        c.drawPath(path, stroke)
    }

    fun shareTournamentChampion(context: Context, tournament: TournamentState) {
        val champ = tournament.champion ?: return
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(Color.parseColor("#F7F0E1"))
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B8860B")
            style = Paint.Style.STROKE
            strokeWidth = 12f
        }
        val crimsonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8E1B24")
            style = Paint.Style.STROKE
            strokeWidth = 4f
        }
        c.drawRoundRect(RectF(42f, 42f, w - 42f, h - 42f), 28f, 28f, goldPaint)
        c.drawRoundRect(RectF(62f, 62f, w - 62f, h - 62f), 20f, 20f, crimsonPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#8E1B24")
            textSize = 62f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B8860B")
            textSize = 36f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#261D17")
            textSize = 72f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5F5145")
            textSize = 32f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }

        c.drawText("TO CRY A JOUST", w / 2f, 185f, titlePaint)
        c.drawText("${tournament.size}-KNIGHT GRAND TOURNAMENT", w / 2f, 250f, labelPaint)
        drawScrollShield(c, w / 2f, 520f, 190f, heraldryHex(champ.heraldry))
        c.drawText("CROWNED CHAMPION", w / 2f, 790f, labelPaint)
        c.drawText(champ.name, w / 2f, 890f, namePaint)
        if (champ.motto.isNotBlank()) {
            c.drawText("“${champ.motto}”", w / 2f, 960f, subPaint)
        }
        val topStory = tournament.storylineFeed.firstOrNull().orEmpty()
        if (topStory.isNotBlank()) {
            c.drawText(topStory.take(50), w / 2f, 1090f, subPaint)
        }
        c.drawText("Original Tabletop Rules v2.0 · Crookedhead Games", w / 2f, 1255f, subPaint)

        val dir = File(context.cacheDir, "scrolls").apply { mkdirs() }
        val file = File(dir, "champion_scroll_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 95, out) }
        bmp.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "${champ.name} conquered the ${tournament.size}-Knight Grand Tournament in To Cry a Joust!")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Coronation Scroll"))
    }

    private fun heraldryHex(h: KnightHeraldry): String = when (h) {
        KnightHeraldry.CRIMSON -> "#B3261E"
        KnightHeraldry.SAPPHIRE -> "#1D4E89"
        KnightHeraldry.GOLD -> "#C69214"
        KnightHeraldry.SABLE -> "#2F2A28"
    }
}
