package com.example.myapp009amynotehub.data

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Hlavní databázová třída – určuje, jaké tabulky (entity) databáze obsahuje
 * a jaká DAO poskytuje. Konkrétní implementaci vygeneruje Room při kompilaci.
 */
@Database(
    entities = [Note::class],
    version = 2, // verze 2: přibyly sloupce createdAt a category
    exportSchema = false
)
abstract class NoteHubDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}
