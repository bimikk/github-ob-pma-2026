package com.example.myapp009amynotehub

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Naformátuje časové razítko; 0 = poznámka z verze 1 (před migrací), datum neznáme. */
fun Context.formatCreatedAt(timestamp: Long): String =
    if (timestamp == 0L) getString(R.string.date_unknown)
    else SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(timestamp))
