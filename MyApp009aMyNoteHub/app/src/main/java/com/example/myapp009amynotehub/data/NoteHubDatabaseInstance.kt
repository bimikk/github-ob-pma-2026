package com.example.myapp009amynotehub.data

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Singleton – v celé aplikaci existuje jen jedna instance databáze.
 */
object NoteHubDatabaseInstance {

    // @Volatile: změna hodnoty je hned vidět ve všech vláknech
    @Volatile
    private var INSTANCE: NoteHubDatabase? = null

    /**
     * MIGRACE z verze 1 na 2 – přidá dva nové sloupce a zachová stávající data:
     * - createdAt (Long → INTEGER)
     * - category (String → TEXT)
     * Sloupce nesmí být NULL, proto mají DEFAULT.
     */
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE note_table ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE note_table ADD COLUMN category TEXT NOT NULL DEFAULT 'General'")
        }
    }

    /**
     * MIGRACE z verze 2 na 3:
     * - nový sloupec tag (TEXT, prázdný = bez štítku),
     * - převod kategorií z českých textů na jazykově neutrální klíče
     *   (kvůli dvojjazyčnosti – text se překládá až v UI).
     */
    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE note_table ADD COLUMN tag TEXT NOT NULL DEFAULT ''")
            db.execSQL(
                """
                UPDATE note_table SET category = CASE category
                    WHEN 'Škola' THEN 'school'
                    WHEN 'Práce' THEN 'work'
                    WHEN 'Osobní' THEN 'personal'
                    ELSE 'general'
                END
                """
            )
        }
    }

    /** Vrátí instanci databáze, při prvním volání ji vytvoří. */
    fun getDatabase(context: Context): NoteHubDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                NoteHubDatabase::class.java,
                "notehub_database"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build()
            INSTANCE = instance
            instance
        }
    }
}
