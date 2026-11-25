# MyApp009aMyNoteHub – poznámkový blok s databází Room

Úkol 009: jednoduchý poznámkový blok s lokální databází **Room** (SQLite) a operacemi CRUD (vytvoření, čtení, úprava, mazání).

## Použité technologie

- **Room 2.8.3** (`room-runtime`, `room-ktx`) + **KSP 2.3.13** (`room-compiler` generuje kód z anotací `@Entity`, `@Dao`, `@Database`),
- verze knihoven a pluginů jsou centrálně v `gradle/libs.versions.toml`,
- ViewBinding, RecyclerView, Kotlin coroutines a Flow.

## Struktura

| Soubor | K čemu slouží |
|---|---|
| `data/Note.kt` | **Entity** – tabulka `note_table` (id, title, content, createdAt, category, tag) |
| `data/NoteDao.kt` | **DAO** – `insert`, `getAllNotes` (Flow), `getNoteById`, `searchNotes`, `filterNotes`, `getAllTags`, `update`, `delete` |
| `data/NoteHubDatabase.kt` | **Database** – seznam entit, verze schématu (3), přístup k DAO |
| `data/NoteHubDatabaseInstance.kt` | **Singleton** databáze + migrace `MIGRATION_1_2` a `MIGRATION_2_3` |
| `data/Categories.kt` | kategorie jako jazykově neutrální klíče (`general`, `school`, `work`, `personal`) + překlad přes string resources |
| `UiUtils.kt` | pomocné funkce pro Spinner, normalizace štítku, přepínání jazyka (`AppLanguage`) |
| `MainActivity.kt` | seznam poznámek (RecyclerView), vyhledávání, filtry kategorie a štítku, přepínač CZ/EN, mazání s potvrzením, FAB „+“ |
| `NoteAdapter.kt` | adaptér RecyclerView; kliknutí na ✏️ / 🗑️ předává přes callbacky do `MainActivity` |
| `AddNoteActivity.kt` | nová poznámka (název, obsah, kategorie, štítek, datum vytvoření) |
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

## Verze 3 – štítky, filtrování, dvojjazyčnost

Doplnění bodů ze zadání, které byly odložené na „později“.

### Štítek + migrace 2 → 3

- Nový sloupec `tag` (jedno slovo, ukládá se bez `#` a malými písmeny; prázdný = bez štítku).
- Kategorie se dřív ukládaly jako české texty („Škola“). Kvůli dvojjazyčnosti se teď ukládá **klíč** (`school`) a text se překládá až v UI. Migrace proto převede i stávající data:
  ```kotlin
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
  ```
- Builder: `.addMigrations(MIGRATION_1_2, MIGRATION_2_3)`, `@Database(version = 3)`.
- **Ověřeno:** verze 3 nainstalovaná přes verzi 2 bez odinstalace – poznámky zůstaly a „Práce“ / „Škola“ se správně zobrazí jako „Work“ / „School“ v angličtině.

### Filtrování podle kategorie a štítku

- Na hlavní obrazovce dva Spinnery: **Všechny kategorie / …** a **Všechny štítky / #…**. Nabídka štítků se plní živě z DB:
  ```kotlin
  @Query("SELECT DISTINCT tag FROM note_table WHERE tag != '' ORDER BY tag")
  fun getAllTags(): Flow<List<String>>
  ```
- Hledání, kategorie i štítek jsou v jednom dotazu (prázdný text / `NULL` = nefiltrovat):
  ```kotlin
  @Query("""
      SELECT * FROM note_table
      WHERE (:search = '' OR title LIKE '%' || :search || '%' OR content LIKE '%' || :search || '%')
        AND (:category IS NULL OR category = :category)
        AND (:tag IS NULL OR tag = :tag)
      ORDER BY id DESC
  """)
  fun filterNotes(search: String, category: String?, tag: String?): Flow<List<Note>>
  ```
- V `MainActivity` jsou tři `MutableStateFlow` (text, kategorie, štítek) spojené přes `combine()` a jeden `collectLatest`.

### Dvojjazyčnost (CZ / EN)

- `res/values/strings.xml` = angličtina (výchozí), `res/values-cs/strings.xml` = čeština. V kódu ani layoutech nejsou žádné natvrdo napsané texty.
- Tlačítko **CZ / EN** vpravo nahoře přepíná jazyk přímo v aplikaci přes `AppCompatDelegate.setApplicationLocales(...)` (per-app language). Aktivita se sama znovu vytvoří s novými texty.
- `res/xml/locales_config.xml` + `android:localeConfig` v manifestu → jazyk aplikace jde nastavit i v Nastavení Androidu 13+; služba `AppLocalesMetadataHolderService` si volbu pamatuje i na starších verzích.

## Splněné části zadání

- CRUD poznámek (název + obsah) nad Room,
- potvrzení při mazání (15.1),
- zobrazení ID v seznamu i při editaci (15.2),
- nové atributy `createdAt` a `category` včetně migrace (15.3, 17),
- kategorie při přidání, zobrazení v seznamu i při editaci (18),
- fulltextové vyhledávání v názvu a obsahu (19),
- oprava pádu FAB na starších telefonech (16),
- **štítek** u poznámky včetně migrace 2 → 3 (zadání: „další atributy – kategorie a štítek“),
- **filtrování** podle kategorie a štítku, kombinovatelné s hledáním (zadání: „filtrování podle štítků a kategorií“),
- **dvojjazyčnost** čeština / angličtina s přepínačem v aplikaci (zadání: „alespoň dvojjazyčná aplikace“).

## Screenshoty

### Verze 1 – CRUD

| Přidání | Seznam | Editace | Mazání s potvrzením |
|---|---|---|---|
| ![Přidání](screenshots/v1_pridani.jpg) | ![Seznam](screenshots/v1_seznam.jpg) | ![Editace](screenshots/v1_editace.jpg) | ![Mazání](screenshots/v1_mazani_dialog.jpg) |

### Verze 2 – migrace, kategorie, vyhledávání

| Po migraci (bez odinstalace) | Výběr kategorie | Nová poznámka s datem | Editace kategorie | Vyhledávání |
|---|---|---|---|---|
| ![Migrace](screenshots/v2_po_migraci.jpg) | ![Spinner](screenshots/v2_kategorie_spinner.jpg) | ![Seznam](screenshots/v2_seznam.jpg) | ![Editace kategorie](screenshots/v2_editace_kategorie.jpg) | ![Vyhledávání](screenshots/v2_vyhledavani.jpg) |

### Verze 3 – štítky, filtry, jazyky

| Po migraci 2→3 (EN) | Čeština | Editace štítku | Seznam se štítky |
|---|---|---|---|
| ![Migrace 2→3](screenshots/v3_po_migraci_en.jpg) | ![Čeština](screenshots/v3_cestina.jpg) | ![Štítek](screenshots/v3_editace_stitek.jpg) | ![Štítky](screenshots/v3_seznam_stitky.jpg) |

| Nabídka štítků | Filtr #room | Filtr Škola + #room | Angličtina s filtrem |
|---|---|---|---|
| ![Nabídka](screenshots/v3_filtr_stitky_nabidka.jpg) | ![Filtr štítek](screenshots/v3_filtr_stitek.jpg) | ![Kombinace](screenshots/v3_filtr_kategorie_stitek.jpg) | ![EN](screenshots/v3_anglictina_filtr.jpg) |
