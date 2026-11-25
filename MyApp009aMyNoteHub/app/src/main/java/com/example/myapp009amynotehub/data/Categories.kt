package com.example.myapp009amynotehub.data

import android.content.Context
import com.example.myapp009amynotehub.R

/**
 * Kategorie poznámek.
 * V databázi se od verze 3 ukládá jazykově neutrální klíč (general, school, …),
 * text pro uživatele se bere ze string resources → funguje česky i anglicky.
 */
object Categories {
    const val DEFAULT = "general"

    val keys = listOf(DEFAULT, "school", "work", "personal")

    private val labels = mapOf(
        "general" to R.string.category_general,
        "school" to R.string.category_school,
        "work" to R.string.category_work,
        "personal" to R.string.category_personal
    )

    /** Text kategorie v aktuálním jazyce aplikace. */
    fun label(context: Context, key: String): String =
        labels[key]?.let { context.getString(it) } ?: key

    /** Texty všech kategorií ve stejném pořadí jako [keys] (pro Spinner). */
    fun labels(context: Context): List<String> = keys.map { label(context, it) }
}
