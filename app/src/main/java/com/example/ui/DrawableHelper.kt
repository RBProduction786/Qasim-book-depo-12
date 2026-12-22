package com.example.ui

import com.example.R
import java.text.NumberFormat
import java.util.Locale

fun formatPkr(amount: Int): String {
    val formatted = NumberFormat.getIntegerInstance(Locale.US).format(amount)
    return "Rs. $formatted"
}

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
