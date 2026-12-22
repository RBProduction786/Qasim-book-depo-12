package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

fun formatPkr(amount: Int): String {
    val formatted = NumberFormat.getIntegerInstance(Locale.US).format(amount)
    return "Rs. $formatted"
}

/**
 * Renders either a bundled drawable resource or a locally saved Photo Picker image (`file:<path>`).
 */
@Composable
fun ProductPhoto(
    drawableKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (drawableKey.startsWith("file:")) {
        val filePath = drawableKey.removePrefix("file:")
        val bitmap = remember(filePath) {
            runCatching {
                val file = File(filePath)
                if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
            }.getOrNull()
        }
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
            return
        }
    }
    Image(
        painter = painterResource(id = drawableForKey(drawableKey)),
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier
    )
}

/**
 * Copies a photo selected via the zero-permission Android Photo Picker into internal storage,
 * downscaled for crisp, fast, memory-safe catalog rendering.
 */
fun savePickedPhotoToInternalStorage(context: Context, uri: Uri): String? {
    return runCatching {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val original = inputStream.use { BitmapFactory.decodeStream(it) } ?: return null

        val maxDim = 900
        val ratio = minOf(
            maxDim.toFloat() / original.width.coerceAtLeast(1),
            maxDim.toFloat() / original.height.coerceAtLeast(1),
            1f
        )
        val scaled = if (ratio < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * ratio).toInt().coerceAtLeast(1),
                (original.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else {
            original
        }

        val dir = File(context.filesDir, "product_photos").apply { mkdirs() }
        val outFile = File(dir, "prod_${UUID.randomUUID().toString().take(8)}.jpg")
        FileOutputStream(outFile).use { fos ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 86, fos)
        }
        if (scaled !== original) scaled.recycle()
        original.recycle()

        "file:${outFile.absolutePath}"
    }.getOrNull()
}

val presetPhotoChoices: List<Pair<String, String>> = listOf(
    "img_cat_books" to "School Books",
    "prod_book_physics" to "Physics",
    "prod_book_math" to "Math",
    "img_cat_stationery" to "Stationery",
    "prod_stat_geometry" to "Geometry Box",
    "prod_stat_pens" to "Pens",
    "img_cat_notebooks" to "Notebooks",
    "prod_nb_a4ream" to "A4 Paper"
)

fun drawableForKey(key: String): Int {
    return when (key) {
        "img_hero_bookstore" -> R.drawable.img_hero_bookstore
        "img_cat_books" -> R.drawable.img_cat_books
        "img_cat_stationery" -> R.drawable.img_cat_stationery
        "img_cat_notebooks" -> R.drawable.img_cat_notebooks
        "prod_book_physics" -> R.drawable.prod_book_physics
        "prod_book_math" -> R.drawable.prod_book_math
        "prod_book_chem" -> R.drawable.prod_book_chem
        "prod_book_bio" -> R.drawable.prod_book_bio
        "prod_book_lit" -> R.drawable.prod_book_lit
        "prod_book_set_primary" -> R.drawable.prod_book_set_primary
        "prod_book_set_middle" -> R.drawable.prod_book_set_middle
        "prod_book_set_science" -> R.drawable.prod_book_set_science
        "prod_book_urdu_counter" -> R.drawable.prod_book_urdu_counter
        "prod_book_shelves" -> R.drawable.prod_book_shelves
        "prod_book_library_top" -> R.drawable.prod_book_library_top
        "prod_book_grammar" -> R.drawable.prod_book_grammar
        "prod_book_islamiat" -> R.drawable.prod_book_islamiat
        "prod_stat_geometry" -> R.drawable.prod_stat_geometry
        "prod_stat_colors" -> R.drawable.prod_stat_colors
        "prod_stat_pens" -> R.drawable.prod_stat_pens
        "prod_stat_pen_blue" -> R.drawable.prod_stat_pen_blue
        "prod_stat_pen_black" -> R.drawable.prod_stat_pen_black
        "prod_stat_pen_red" -> R.drawable.prod_stat_pen_red
        "prod_stat_pencils" -> R.drawable.prod_stat_pencils
        "prod_stat_sharpener" -> R.drawable.prod_stat_sharpener
        "prod_stat_eraser" -> R.drawable.prod_stat_eraser
        "prod_stat_scissors" -> R.drawable.prod_stat_scissors
        "prod_stat_stapler" -> R.drawable.prod_stat_stapler
        "prod_stat_highlighters" -> R.drawable.prod_stat_highlighters
        "prod_stat_glue" -> R.drawable.prod_stat_glue
        "prod_stat_sticky" -> R.drawable.prod_stat_sticky
        "prod_stat_ruler" -> R.drawable.prod_stat_ruler
        "prod_stat_compass" -> R.drawable.prod_stat_compass
        "prod_nb_drawing" -> R.drawable.prod_nb_drawing
        "prod_nb_spiral" -> R.drawable.prod_nb_spiral
        "prod_nb_register" -> R.drawable.prod_nb_register
        "prod_nb_a4ream" -> R.drawable.prod_nb_a4ream
        "prod_nb_charts" -> R.drawable.prod_nb_charts
        "prod_nb_leather" -> R.drawable.prod_nb_leather
        "prod_nb_brass_pens" -> R.drawable.prod_nb_brass_pens
        "prod_svc_photocopy_bw" -> R.drawable.prod_svc_photocopy_bw
        "prod_svc_color_print" -> R.drawable.prod_svc_color_print
        "prod_svc_store_desk" -> R.drawable.prod_svc_store_desk
        else -> R.drawable.img_cat_books
    }
}
