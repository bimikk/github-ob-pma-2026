# MyApp010aSharedTaskList – sdílený seznam úkolů (Firebase Cloud Firestore)

Úkol 010: seznam úkolů uložený v cloudové NoSQL databázi **Cloud Firestore**. Všechna zařízení s aplikací sdílí stejná data a změny se mezi nimi propisují v reálném čase. Při dokončení úkolu (a při novém úkolu) se zobrazí notifikace.

## Firebase projekt

- Projekt ve Firebase konzoli: **MyApp010aSharedTaskList**, bez Google Analytics.
- Cloud Firestore: Standard edition, umístění `europe-west3` (Frankfurt), **testovací režim** (čtení i zápis povolené na 30 dní).
- Registrovaná Android aplikace: `com.example.myapp010asharedtasklist`.

> **`app/google-services.json` není v repozitáři** (je v `.gitignore`). Obsahuje API klíč projektu a s testovacími pravidly by kdokoli mohl do databáze zapisovat. Pro sestavení si ho stáhněte z Firebase konzole (Project settings → Your apps → google-services.json) a vložte do složky `app/`.

## Gradle

Verze jsou v `gradle/libs.versions.toml`:

```toml
googleServices = "4.6.0"
firebaseBom = "35.2.0"
```

- projektový `build.gradle.kts`: `alias(libs.plugins.google.services) apply false` – plugin jen deklarujeme,
- modulový `build.gradle.kts`: `alias(libs.plugins.google.services)` – plugin čte `google-services.json` a vygeneruje z něj konfiguraci,
- závislosti: `platform(libs.firebase.bom)` + `libs.firebase.firestore` (verzi knihovny určuje BoM).

## Struktura dat ve Firestore

```
tasks_2026                      ← kolekce
└── jkhilGwMdB5UFG73twJz        ← dokument (náhodné ID z .add())
    ├── title: "Uklidit"
    ├── completed: true
    ├── createdAt: 1795688762493
    └── author: "sdk_gphone64_arm64"
```

## Soubory

| Soubor | K čemu slouží |
|---|---|
| `Task.kt` | datová třída úkolu – `title`, `completed` (podle wiki) + `@DocumentId id`, `createdAt` (řazení), `author` (model zařízení, ze kterého byl úkol přidán) |
| `TaskAdapter.kt` | RecyclerView adapter – checkbox (splněno), přeškrtnutí hotového úkolu, ikona koše; akce předává callbacky `onChecked` / `onDelete` |
| `MainActivity.kt` | CRUD nad Firestore, realtime posluchač, notifikace |
| `item_task.xml`, `activity_main.xml` | layout řádku a hlavní obrazovky (pole + tlačítko Přidat, souhrn „Hotovo X z Y“, seznam) |

## CRUD

| Operace | Kód |
|---|---|
| **Create** | `db.collection("tasks_2026").add(task)` – Firestore vygeneruje 20znakové ID |
| **Read** | `addSnapshotListener { … toObjects(Task::class.java) }` + `orderBy("createdAt")` – posluchač běží v `onStart()`, v `onStop()` se odpojí |
| **Update** | `document(task.id).update("completed", !task.completed)` |
| **Delete** | `document(task.id).delete()` |

**Rozdíl oproti wiki:** wiki hledá úkol pro update/delete dotazem `whereEqualTo("title", …)`. Tady je díky anotaci `@DocumentId` ID dokumentu přímo v objektu `Task`, takže se pracuje rovnou s konkrétním dokumentem. Je to o jeden dotaz méně a funguje to správně i u dvou úkolů se stejným názvem.

## Notifikace (010c)

- `createNotificationChannel()` – kanál `tasks_channel` (od API 26),
- `requestNotificationPermission()` – žádost o `POST_NOTIFICATIONS` (Android 13+), oprávnění je i v manifestu,
- `showNotification()` – před zobrazením znovu ověří oprávnění,
- `detectChanges(old, new)` – porovná předchozí a nový snapshot podle ID dokumentu:
  - úkol dříve nesplněný a teď splněný → **„Úkol dokončen“**,
  - nový dokument → **„Nový úkol“** (navíc oproti wiki),
  - při prvním načtení seznamu se notifikace nezobrazují.

## Ověření v emulátoru

1. Po spuštění aplikace požádá o povolení notifikací.
2. Přidání úkolů „Nakoupit“ a „Uklidit“ → uloží se do Firestore a hned se ukážou v seznamu.
3. Zaškrtnutí „Nakoupit“ → `completed = true`, úkol se přeškrtne, „Hotovo 1 z 2“.
4. **Realtime:** ve Firebase konzoli jsem u „Uklidit“ ručně změnil `completed` na `true` → aplikace se sama aktualizovala („Hotovo 2 z 2“) a zobrazila notifikaci, stejně jako by úkol odškrtl někdo na jiném zařízení.
5. Smazání „Uklidit“ ikonou koše → zmizí z aplikace i z Firestore.

## SQL (Room) × Firestore

| | Room / SQLite (úkol 009) | Cloud Firestore (úkol 010) |
|---|---|---|
| Kde jsou data | lokálně v telefonu | v cloudu, sdílená mezi zařízeními |
| Struktura | tabulka → řádky → sloupce, pevné schéma | kolekce → dokumenty → pole, volné schéma |
| Změna struktury | migrace (`ALTER TABLE`, verze DB) | stačí zapsat nové pole, migrace není potřeba |
| ID | `AUTOINCREMENT` 1, 2, 3… | náhodné 20znakové ID (bez kolizí i offline) |
| Aktualizace UI | Flow z Room | `addSnapshotListener` – server sám pošle změnu |

## Screenshoty

| Povolení notifikací | Přidání a odškrtnutí | Změna z konzole (realtime) | Po smazání |
|---|---|---|---|
| ![Povolení](screenshots/01_povoleni_notifikaci.jpg) | ![Seznam](screenshots/02_seznam_hotovo.jpg) | ![Realtime](screenshots/03_realtime_z_konzole.jpg) | ![Smazání](screenshots/05_po_smazani.jpg) |

Data ve Firebase konzoli (kolekce `tasks_2026`):

![Firestore konzole](screenshots/04_firestore_konzole.png)
