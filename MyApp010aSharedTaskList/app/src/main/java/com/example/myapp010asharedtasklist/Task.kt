package com.example.myapp010asharedtasklist

import com.google.firebase.firestore.DocumentId

/**
 * Jeden úkol = jeden dokument v kolekci Firestore.
 * Výchozí hodnoty jsou nutné – Firestore při čtení (toObjects) vytváří objekt
 * prázdným konstruktorem a pole doplňuje podle názvů.
 */
data class Task(
    @DocumentId val id: String = "",       // ID dokumentu (např. ElXS6593Kpw5H4Y70gV3), do dokumentu se neukládá
    val title: String = "",                // text úkolu
    val completed: Boolean = false,        // splněno?
    val createdAt: Long = 0L,              // čas přidání – podle něj řadíme seznam
    val author: String = ""                // zařízení, ze kterého byl úkol přidán (ukázka sdílení)
)
