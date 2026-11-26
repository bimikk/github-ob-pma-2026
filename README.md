# PMA 2026

Repozitář s úkoly z předmětu Programování mobilních aplikací – Ondřej Bím.

## 1. cvičení (24. 9. 2026)

- **Úkol 001:** založení repozitáře.
- **Úkol 002:** příprava Android Studia a první aplikace [MyApp001](MyApp001) – hra na hádání čísla 1–100 (rady PŘIDEJ / UBER, počet pokusů, nová hra).

## 2. cvičení (1. 10. 2026)

- **Úkol 003:** Hoď kostkou ve dvou verzích:
  - [MyApp003Xml](MyApp003Xml) – XML layout + `findViewById`,
  - [MyApp003Compose](MyApp003Compose) – Jetpack Compose.
  - **Vlastní vylepšení (obě verze):** statistika hodů (počty stěn ⚀–⚅, průměr, vynulování) a zlatě zvýrazněná šestka.
  - **Porovnání:** v XML kód ručně přepisuje text a barvu `TextView`; v Compose se mění jen stav a UI se překreslí samo. Podrobněji v README obou složek.

## 3. cvičení (8. 10. 2026)

- **Úkol 004:** [MyApp004Objednavka](MyApp004Objednavka) – objednávka bot (Nike, Adidas, Hoka), XML layout (LinearLayout) + View Binding.
  - RadioButtony mění obrázek boty, CheckBoxy upřesňují konfiguraci, tlačítko **Objednat** vypíše souhrn objednávky.

## 4. cvičení (15. 10. 2026)

- **Úkol 005:** [MyApp005ObjednavkaV2](MyApp005ObjednavkaV2) – objednávka bot V2 na dvou obrazovkách.
  - Hlavní obrazovka v `ConstraintLayout`: výběr modelu (RadioGroup), příplatková výbava (CheckBoxy), průběžný přepočet ceny.
  - Rekapitulace (`SummaryActivity`) ve `ScrollView`: data předaná přes `Intent`, obchodní podmínky, tlačítko **Zpět k úpravě**.
  - ViewBinding, bez `findViewById`.
  - **Návazný úkol:** přehled možností trvalého ukládání objednávek v README složky.

## 5. cvičení (22. 10. 2026)

- **Úkol 007:** fragmenty.
  - [MyApp007aFragments](MyApp007aFragments) – dvě tlačítka přepínají prázdný Fragment A a Fragment B (`FragmentContainerView`, `replace`).
  - [MyApp007bFragmentsExample1](MyApp007bFragmentsExample1) – vlastní aplikace **Tréninkový deník** se třemi fragmenty (Dnes, Historie, Statistiky) a spodní navigací; data sdílená mezi fragmenty.

## 6. cvičení (5. 11. 2026)

- **Úkol 008:** trvalé ukládání dat – hráčský profil (přezdívka + Hardcore režim) ve dvou verzích:
  - [MyApp008aSharedPref](MyApp008aSharedPref) – SharedPreferences, `commit()` a `Thread.sleep(3000)` na hlavním vlákně → aplikace během ukládání zamrzne.
  - [MyApp008bDataStore](MyApp008bDataStore) – Jetpack DataStore, coroutine s `delay(3000)` → UI reaguje, potvrzení přes Snackbar s tlačítkem Zpět.
  - **Návazný úkol:** počítadlo kliknutí „test reflexů“, na kterém je rozdíl blokujícího a neblokujícího ukládání vidět.

## 7. cvičení (12. 11. 2026)

- **Úkol 009:** [MyApp009aMyNoteHub](MyApp009aMyNoteHub) – poznámkový blok s databází **Room**.
  - CRUD poznámek (Entity, DAO, Database, singleton), seznam v RecyclerView sledující `Flow`.
  - Mazání s potvrzovacím dialogem, zobrazení ID poznámky.
  - Nové atributy datum vytvoření a kategorie + **migrace DB 1 → 2** ověřená bez odinstalace aplikace.
  - Fulltextové vyhledávání v názvu i obsahu.
  - **Verze 3:** štítky (migrace DB 2 → 3), filtrování podle kategorie a štítku, dvojjazyčnost CZ / EN s přepínačem v aplikaci.

## 8. cvičení (26. 11. 2026)

- **Úkol 010:** [MyApp010aSharedTaskList](MyApp010aSharedTaskList) – sdílený seznam úkolů ve **Firebase Cloud Firestore**.
  - CRUD nad kolekcí `tasks_2026`, realtime synchronizace přes `addSnapshotListener` (ověřeno změnou přímo ve Firebase konzoli).
  - Notifikace při dokončení úkolu a při novém úkolu (kanál, oprávnění `POST_NOTIFICATIONS`).
  - `google-services.json` není v repozitáři (`.gitignore`).
