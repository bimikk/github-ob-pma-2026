# MyApp009aMyNoteHub – poznámkový blok s databází Room

Úkol 009: jednoduchý poznámkový blok s lokální databází **Room** (SQLite) a operacemi CRUD (vytvoření, čtení, úprava, mazání).

## Použité technologie

- **Room 2.8.3** (`room-runtime`, `room-ktx`) + **KSP 2.3.13** (`room-compiler` generuje kód z anotací `@Entity`, `@Dao`, `@Database`),
- verze knihoven a pluginů jsou centrálně v `gradle/libs.versions.toml`,
- ViewBinding, RecyclerView, Kotlin coroutines a Flow.

## Struktura

| Soubor | K čemu slouží |
|---|---|
| `data/Note.kt` | **Entity** – tabulka `note_table` (id, title, content, createdAt, category) |
| `data/NoteDao.kt` | **DAO** – `insert`, `getAllNotes` (Flow), `getNoteById`, `searchNotes`, `update`, `delete` |
| `data/NoteHubDatabase.kt` | **Database** – seznam entit, verze schématu (2), přístup k DAO |
| `data/NoteHubDatabaseInstance.kt` | **Singleton** databáze + migrace `MIGRATION_1_2` |
| `data/Categories.kt` | kategorie pro Spinner (General, Škola, Práce, Osobní) |
| `MainActivity.kt` | seznam poznámek (RecyclerView), vyhledávání, mazání s potvrzením, FAB „+“ |
| `NoteAdapter.kt` | adaptér RecyclerView; kliknutí na ✏️ / 🗑️ předává přes callbacky do `MainActivity` |
| `AddNoteActivity.kt` | nová poznámka (název, obsah, kategorie, datum vytvoření) |
| `EditNoteActivity.kt` | úprava poznámky podle ID z Intentu, zobrazení ID a data vytvoření |

## Jak to funguje

- Seznam sleduje `Flow` z Room – každá změna v databázi (přidání, úprava, smazání) se v seznamu projeví sama, bez ručního obnovování.
- Zápisy do databáze běží v coroutine na `Dispatchers.IO`, UI se nezablokuje.
- **Mazání** – po kliknutí na 🗑️ se zobrazí dialog „Opravdu chcete smazat tuto poznámku?“ (ANO / NE).
- **Editace** – do `EditNoteActivity` se posílá jen `note_id`, poznámka se načte z DB přes `getNoteById()`. Při uložení `copy()` zachová ID i datum vytvoření.
- **Vyhledávání** – `SearchView` zapisuje text do `MutableStateFlow`; jeden `collectLatest` podle něj sleduje buď `getAllNotes()`, nebo `searchNotes()` (`LIKE '%' || :search || '%'` nad názvem i obsahem).
- FAB používá `android:backgroundTint="?attr/colorPrimary"` – bez systémové barvy, která na starších telefonech shazovala aplikaci.

## Migrace databáze 1 → 2

Verze 1 měla jen `id`, `title`, `content`. Ve verzi 2 přibyly sloupce `createdAt` a `category`. Kroky:

1. v `@Database` zvýšit `version = 2`,
2. napsat migraci:
   ```kotlin
   private val MIGRATION_1_2 = object : Migration(1, 2) {
       override fun migrate(db: SupportSQLiteDatabase) {
           db.execSQL("ALTER TABLE note_table ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
           db.execSQL("ALTER TABLE note_table ADD COLUMN category TEXT NOT NULL DEFAULT 'General'")
       }
   }
   ```
3. přidat ji do builderu: `.addMigrations(MIGRATION_1_2)`.

**Ověřeno v emulátoru:** ve verzi 1 jsem vytvořil poznámky, pak nainstaloval verzi 2 **bez odinstalace**. Poznámky zůstaly, dostaly kategorii `General` a datum `0`, které aplikace zobrazí jako „datum neznámé (z verze 1)“.

## Splněné části zadání

- CRUD poznámek (název + obsah) nad Room,
- potvrzení při mazání (15.1),
- zobrazení ID v seznamu i při editaci (15.2),
- nové atributy `createdAt` a `category` včetně migrace (15.3, 17),
- kategorie při přidání, zobrazení v seznamu i při editaci (18),
- fulltextové vyhledávání v názvu a obsahu (19),
- oprava pádu FAB na starších telefonech (16).

Všechny texty jsou v `res/values/strings.xml`, takže půjde snadno doplnit další jazykovou verzi (další plánované rozšíření: štítky, filtrování podle kategorie a štítku, dvojjazyčnost).

## Screenshoty

### Verze 1 – CRUD

| Přidání | Seznam | Editace | Mazání s potvrzením |
|---|---|---|---|
| ![Přidání](screenshots/v1_pridani.jpg) | ![Seznam](screenshots/v1_seznam.jpg) | ![Editace](screenshots/v1_editace.jpg) | ![Mazání](screenshots/v1_mazani_dialog.jpg) |

### Verze 2 – migrace, kategorie, vyhledávání

| Po migraci (bez odinstalace) | Výběr kategorie | Nová poznámka s datem | Editace kategorie | Vyhledávání |
|---|---|---|---|---|
| ![Migrace](screenshots/v2_po_migraci.jpg) | ![Spinner](screenshots/v2_kategorie_spinner.jpg) | ![Seznam](screenshots/v2_seznam.jpg) | ![Editace kategorie](screenshots/v2_editace_kategorie.jpg) | ![Vyhledávání](screenshots/v2_vyhledavani.jpg) |
