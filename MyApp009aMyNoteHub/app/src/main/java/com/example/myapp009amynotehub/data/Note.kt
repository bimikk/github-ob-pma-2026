package com.example.myapp009amynotehub.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity = jedna tabulka v databázi.
 * Každá instance třídy Note odpovídá jednomu řádku v tabulce note_table.
 */
@Entity(tableName = "note_table")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0, // ID poznámky, generuje se automaticky
    val title: String,                                // název poznámky
    val content: String,                              // obsah poznámky

    // verze 2 – nový atribut 1: časové razítko vytvoření
    val createdAt: Long = System.currentTimeMillis(),

    // verze 2 – nový atribut 2: kategorie (od verze 3 jazykově neutrální klíč, např. "school")
    val category: String = Categories.DEFAULT,

    // verze 3 – nový atribut 3: štítek (jedno slovo bez #, prázdný = bez štítku)
    val tag: String = ""
)
