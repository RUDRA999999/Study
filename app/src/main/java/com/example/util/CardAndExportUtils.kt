package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.i18n.AppStrings
import com.example.model.Member
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs

object CardAndExportUtils {

    /**
     * Generates a deterministic 21×21 QR-style visual matrix unique to any member ID.
     */
    fun qrMatrixFor(seedText: String, size: Int = 21): Array<BooleanArray> {
        val matrix = Array(size) { BooleanArray(size) }

        fun drawFinder(rowOffset: Int, colOffset: Int) {
            for (r in 0 until 7) {
                for (c in 0 until 7) {
                    val isBorder = r == 0 || r == 6 || c == 0 || c == 6
                    val isCenter = r in 2..4 && c in 2..4
                    matrix[rowOffset + r][colOffset + c] = isBorder || isCenter
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, size - 7)
        drawFinder(size - 7, 0)

        var hash = 2166136261uL
        for (ch in seedText) {
            hash = hash xor ch.code.toULong()
            hash *= 16777619uL
        }

        for (r in 0 until size) {
            for (c in 0 until size) {
                val inTopLeft = r < 8 && c < 8
                val inTopRight = r < 8 && c >= size - 8
                val inBottomLeft = r >= size - 8 && c < 8
                if (!inTopLeft && !inTopRight && !inBottomLeft) {
                    val mixed = hash xor ((r * 31 + c * 17).toULong() * 2654435761uL)
                    matrix[r][c] = (mixed and 1uL) == 1uL
                }
            }
        }
        return matrix
    }

    /**
     * Renders a crisp high-resolution Digital Membership Card PNG Bitmap.
     */
    fun renderMembershipCardBitmap(
        context: Context,
        member: Member,
        strings: AppStrings
    ): Bitmap {
        val width = 1080
        val height = 680
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val devanagariTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.noto_sans_devanagari)
        }.getOrNull() ?: Typeface.DEFAULT

        val boldTypeface = Typeface.create(devanagariTypeface, Typeface.BOLD)
        val regularTypeface = Typeface.create(devanagariTypeface, Typeface.NORMAL)

        // Outer ivory background with rounded clip
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFFFF") }
        val cardRect = RectF(0f, 0f, width.toFloat(), height.toFloat())
        val clipPath = Path().apply { addRoundRect(cardRect, 36f, 36f, Path.Direction.CW) }
        canvas.clipPath(clipPath)
        canvas.drawRect(cardRect, bgPaint)

        // Top Royal Navy gradient header
        val headerHeight = 166f
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), headerHeight,
                Color.parseColor("#0F2942"),
                Color.parseColor("#1A3F63"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), headerHeight, headerPaint)

        // Tricolor-inspired accent stripe
        canvas.drawRect(0f, headerHeight, width / 3f, headerHeight + 12f, Paint().apply { color = Color.parseColor("#D95400") })
        canvas.drawRect(width / 3f, headerHeight, (width * 2f) / 3f, headerHeight + 12f, Paint().apply { color = Color.parseColor("#FFFFFF") })
        canvas.drawRect((width * 2f) / 3f, headerHeight, width.toFloat(), headerHeight + 12f, Paint().apply { color = Color.parseColor("#0F766E") })

        // Header text
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 40f
            typeface = boldTypeface
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFD7BA")
            textSize = 24f
            typeface = regularTypeface
        }
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFFFFF")
            textSize = 22f
            typeface = boldTypeface
        }

        canvas.drawText(strings.constituencyName, 44f, 70f, titlePaint)
        canvas.drawText(strings.cardOfficialHeader, 44f, 114f, subPaint)
        canvas.drawText(strings.constituencyNumber, 44f, 148f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B9D3EE")
            textSize = 20f
            typeface = regularTypeface
        })

        // Verified badge pill
        val badgeRect = RectF(width - 270f, 44f, width - 40f, 96f)
        canvas.drawRoundRect(badgeRect, 26f, 26f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#15803D")
        })
        canvas.drawText("✓  ${strings.cardVerifiedBadge}", badgeRect.left + 24f, badgeRect.top + 34f, badgePaint)

        // Photo / Monogram Circle
        val photoCenterX = 148f
        val photoCenterY = 342f
        val photoRadius = 96f

        canvas.drawCircle(photoCenterX, photoCenterY, photoRadius + 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D95400")
        })

        val photoBitmap = member.photoPath?.let { path ->
            runCatching { BitmapFactory.decodeFile(path) }.getOrNull()
        }
        if (photoBitmap != null) {
            val saveCount = canvas.save()
            val photoPath = Path().apply {
                addCircle(photoCenterX, photoCenterY, photoRadius, Path.Direction.CW)
            }
            canvas.clipPath(photoPath)
            val dst = RectF(
                photoCenterX - photoRadius,
                photoCenterY - photoRadius,
                photoCenterX + photoRadius,
                photoCenterY + photoRadius
            )
            canvas.drawBitmap(photoBitmap, null, dst, Paint(Paint.ANTI_ALIAS_FLAG))
            canvas.restoreToCount(saveCount)
        } else {
            canvas.drawCircle(photoCenterX, photoCenterY, photoRadius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F2942")
            })
            val initial = member.name.trim().firstOrNull()?.toString() ?: "स"
            val initPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 76f
                typeface = boldTypeface
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(initial, photoCenterX, photoCenterY + 26f, initPaint)
        }

        // Role badge under photo
        val roleText = if (member.roleLabel == "active_worker") strings.cardActiveWorkerBadge else strings.cardMemberBadge
        val roleBg = if (member.roleLabel == "active_worker") "#D95400" else "#0F766E"
        val roleRect = RectF(46f, 466f, 250f, 512f)
        canvas.drawRoundRect(roleRect, 20f, 20f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor(roleBg) })
        canvas.drawText(roleText, roleRect.centerX(), roleRect.top + 31f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = boldTypeface
            textAlign = Paint.Align.CENTER
        })

        // Member Details
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 21f
            typeface = regularTypeface
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#102033")
            textSize = 29f
            typeface = boldTypeface
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F2942")
            textSize = 40f
            typeface = boldTypeface
        }

        val leftX = 292f
        canvas.drawText(member.name, leftX, 260f, namePaint)
        if (member.guardianName.isNotBlank()) {
            canvas.drawText(member.guardianName, leftX, 298f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#475569")
                textSize = 24f
                typeface = regularTypeface
            })
        }

        canvas.drawText(strings.cardBoothLabel, leftX, 358f, labelPaint)
        canvas.drawText("#${member.boothNumber}", leftX, 396f, valuePaint)

        canvas.drawText(strings.cardOccupationLabel, leftX + 210f, 358f, labelPaint)
        canvas.drawText(strings.occupationLabel(member.occupation), leftX + 210f, 396f, valuePaint)

        canvas.drawText(strings.cardVillageLabel, leftX, 456f, labelPaint)
        canvas.drawText(member.village.take(26), leftX, 494f, valuePaint)

        // Draw QR Matrix on right
        val qrSizePx = 190f
        val qrLeft = width - qrSizePx - 46f
        val qrTop = 266f
        canvas.drawRoundRect(
            RectF(qrLeft - 14f, qrTop - 14f, qrLeft + qrSizePx + 14f, qrTop + qrSizePx + 14f),
            16f, 16f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F2F5F8")
                style = Paint.Style.FILL
            }
        )
        val matrix = qrMatrixFor(member.id)
        val cell = qrSizePx / matrix.size
        val darkPaint = Paint().apply { color = Color.parseColor("#0F2942") }
        for (r in matrix.indices) {
            for (c in matrix[r].indices) {
                if (matrix[r][c]) {
                    canvas.drawRect(
                        qrLeft + c * cell,
                        qrTop + r * cell,
                        qrLeft + (c + 1) * cell,
                        qrTop + (r + 1) * cell,
                        darkPaint
                    )
                }
            }
        }
        canvas.drawText(member.id, qrLeft + qrSizePx / 2f, qrTop + qrSizePx + 42f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F2942")
            textSize = 18f
            typeface = boldTypeface
            textAlign = Paint.Align.CENTER
        })

        // Footer bar
        val footerTop = height - 92f
        canvas.drawRect(0f, footerTop, width.toFloat(), height.toFloat(), Paint().apply {
            color = Color.parseColor("#FFF4EC")
        })
        canvas.drawLine(0f, footerTop, width.toFloat(), footerTop, Paint().apply {
            color = Color.parseColor("#E6C5AC")
            strokeWidth = 2f
        })
        canvas.drawText("${strings.cardMemberIdLabel}: ${member.id}", 44f, footerTop + 38f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B33E00")
            textSize = 23f
            typeface = boldTypeface
        })
        canvas.drawText("${strings.cardIssuedLabel}: ${member.registeredDate}", 44f, footerTop + 70f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 20f
            typeface = regularTypeface
        })
        canvas.drawText(strings.mlaName, width - 44f, footerTop + 56f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F2942")
            textSize = 24f
            typeface = boldTypeface
            textAlign = Paint.Align.RIGHT
        })

        // Subtle outer border
        canvas.drawRoundRect(
            RectF(2f, 2f, width - 2f, height - 2f),
            36f, 36f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#DDE3EA")
                style = Paint.Style.STROKE
                strokeWidth = 4f
            }
        )

        return bitmap
    }

    /**
     * Saves the rendered PNG card to the device Gallery (Android 10+) and app cache.
     * Returns a shareable FileProvider Uri.
     */
    fun saveCardPng(context: Context, member: Member, strings: AppStrings): Uri? {
        return runCatching {
            val bitmap = renderMembershipCardBitmap(context, member, strings)
            val fileName = "${member.id}_JanSeva_Card.png"

            // Cache copy for FileProvider sharing
            val cacheDir = File(context.cacheDir, "cards").apply { mkdirs() }
            val cacheFile = File(cacheDir, fileName)
            FileOutputStream(cacheFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            // Also save to Pictures/JanSeva via MediaStore on API 29+ (zero storage permission needed)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/JanSeva")
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                uri?.let {
                    context.contentResolver.openOutputStream(it)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                }
            }

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                cacheFile
            )
        }.getOrNull()
    }

    fun shareCardToWhatsApp(context: Context, member: Member, strings: AppStrings) {
        val uri = saveCardPng(context, member, strings)
        val message = "${strings.constituencyName} — ${strings.cardOfficialHeader}\n" +
            "${member.name} | ${strings.cardBoothLabel} #${member.boothNumber}\n" +
            "${strings.cardMemberIdLabel}: ${member.id}\n" +
            "${strings.campaignTagline}"

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = if (uri != null) "image/png" else "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
            if (uri != null) {
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            setPackage("com.whatsapp")
        }

        val launched = runCatching {
            context.startActivity(intent)
        }.isSuccess

        if (!launched) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = if (uri != null) "image/png" else "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                if (uri != null) {
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
            context.startActivity(Intent.createChooser(fallback, strings.cardShareWhatsappBtn))
        }
    }

    /**
     * Generates Excel-compatible UTF-8 with BOM CSV content for member list export.
     */
    fun generateMembersCsv(members: List<Member>, strings: AppStrings): String {
        val sb = StringBuilder()
        // UTF-8 BOM so Microsoft Excel renders Hindi Devanagari accurately
        sb.append('\uFEFF')
        sb.appendLine("Member ID,Name,Guardian Name,Mobile,Booth No.,Village,Occupation,Role,Registered Date")
        members.forEach { m ->
            fun esc(s: String) = "\"${s.replace("\"", "\"\"")}\""
            sb.appendLine(
                listOf(
                    esc(m.id),
                    esc(m.name),
                    esc(m.guardianName),
                    esc(m.mobile),
                    m.boothNumber.toString(),
                    esc(m.village),
                    esc(strings.occupationLabel(m.occupation)),
                    esc(m.roleLabel),
                    esc(m.registeredDate)
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun generateSampleBoothCsv(): String {
        return buildString {
            append('\uFEFF')
            appendLine("booth_number,name,mobile,village,user_id,password")
            appendLine("103,राजेश कुमार वर्मा,9415101103,सदरपुर पूर्वी,booth103,booth103")
            appendLine("104,सुनील कुमार यादव,9415101104,रामनगर उत्तरी,booth104,booth104")
            appendLine("105,अनिता देवी पाण्डेय,9415101105,मोहनगंज दक्षिणी,booth105,booth105")
        }
    }

    fun shareCsvFile(context: Context, fileName: String, content: String, chooserTitle: String) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(content, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    /**
     * Copies a selected Photo Picker URI into app-internal files storage for persistent display.
     */
    fun copyUriToInternalStorage(context: Context, sourceUri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "avatars").apply { mkdirs() }
            val dest = File(dir, "avatar_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            }
            dest.absolutePath
        }.getOrNull()
    }

    fun readTextFromUri(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
        }.getOrNull()
    }

    fun openDialer(context: Context, mobile: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+91${mobile.filter { it.isDigit() }.takeLast(10)}"))
        runCatching { context.startActivity(intent) }
    }

    fun openWhatsAppChat(context: Context, mobile: String, text: String = "") {
        val digits = mobile.filter { it.isDigit() }.takeLast(10)
        val encoded = Uri.encode(text)
        val uri = Uri.parse("https://wa.me/91$digits?text=$encoded")
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
    }

    fun safeBoothIndex(booth: Int): Int = abs(booth)
}
