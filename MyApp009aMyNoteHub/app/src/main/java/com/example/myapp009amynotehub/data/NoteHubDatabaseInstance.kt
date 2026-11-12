package com.example.myapp009amynotehub.data

import android.content.Context
import androidx.room.Room

/**
 * Singleton – v celé aplikaci existuje jen jedna instance databáze.
 */
object NoteHubDatabaseInstance {

    // @Volatile: změna hodnoty je hned vidět ve všech vláknech
    @Volatile
    private var INSTANCE: NoteHubDatabase? = null

    /** Vrátí instanci databáze, při prvním volání ji vytvoří. */
    fun getDatabase(context: Context): NoteHubDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                NoteHubDatabase::class.java,
                "notehub_database"
            ).build()
            INSTANCE = instance
            instance
        }
    }
}
