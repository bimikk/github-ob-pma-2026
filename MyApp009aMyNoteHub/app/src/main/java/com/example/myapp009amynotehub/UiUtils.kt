package com.example.myapp009amynotehub

import android.content.Context
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

/** ArrayAdapter pro Spinner se standardními layouty. */
fun Context.spinnerAdapter(items: List<String>): ArrayAdapter<String> =
    ArrayAdapter(this, android.R.layout.simple_spinner_item, items.toMutableList()).also {
        it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
    }

/** Zjednodušený listener výběru položky ve Spinneru. */
fun Spinner.onItemSelected(action: (position: Int) -> Unit) {
    onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) =
            action(position)

        override fun onNothingSelected(parent: AdapterView<*>?) = Unit
    }
}

/** Štítek uložíme bez „#“, malými písmeny a bez mezer (jedno slovo). */
fun normalizeTag(raw: String): String =
    raw.trim().removePrefix("#").lowercase(Locale.ROOT).replace(Regex("\\s+"), "-")

/**
 * Dvojjazyčnost – přepínání jazyka přímo v aplikaci (per-app language).
 * Jazyky jsou v res/values (angličtina, výchozí) a res/values-cs (čeština).
 */
object AppLanguage {

    /** Aktuální jazyk aplikace: „cs“, nebo „en“. */
    fun current(): String {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        val lang = if (!appLocales.isEmpty) appLocales[0]?.language else Locale.getDefault().language
        return if (lang == "cs") "cs" else "en"
    }

    /** Přepne cs ↔ en; AppCompat aktivitu sám znovu vytvoří s novými texty. */
    fun toggle() {
        val next = if (current() == "cs") "en" else "cs"
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(next))
    }
}
