# AGENTS.md — vis_reservation

## 1. Co projekt je a kam směřuje
JavaFX desktop aplikace s H2 databází. Aktuálně jde o **šablonu**
(objednávkový systém: Item / Order / Customer / Address / User), která
slouží jako ukázka architektury a návrhových vzorů pro předmět VIS.

**Cíl:** šablonu přepsat na **systém pro organizaci speedcubingových
soutěží**. Důraz není na složitosti databáze, ale na:
- správné rozvrstvení (presentation → domain → data),
- návrhové vzory v jednotlivých vrstvách,
- alespoň 5 netriviálních use case,
- **dva funkční způsoby uložení dat** (SQL + CSV).

Jazyk UI a komentářů: čeština. Kód: Java 17, Maven, JavaFX 21.

## 2. Zadání projektu (zadani.txt) — bodované výstupy
| Body | Výstup |
|------|--------|
| [2/1] | Vize (systém z pohledu zákazníka) |
| [4/2] | Funkční specifikace (use case model, popis UC, UC diagram, diagramy aktivit) |
| [3/2] | Technická specifikace (první model domény, technologie a postupy) |
| [2/1] | Skica UI (wireframe / prototyp) |
| [4/2] | Návrh doménového modelu (statický diagram tříd, sekvenční diagram, použité vzory) |
| [2/1] | Popis architektury (logické/fyzické vrstvy, diagram komponent) |
| [10/6] | **Implementace**: konzistentní funkční část, vysoký důraz na architekturu a návrh, jednoduché UI, **≥5 netriviálních UC**, **2 způsoby uložení dat** |

Poznámka: čísla v hranatých závorkách jsou `[max/…]`; rozhodující je
poslední implementační bod.

## 3. Cílový systém — speedcubing soutěže
Datový model je záměrně **zjednodušený** pro H2 a pro účely demonstrace
vzorů.

### 3.1 Cílové entity (8 + User)
| Entita | Klíčové atributy | Poznámka |
|--------|------------------|----------|
| `Competitor` | id, wcaId?, firstName, lastName, nationality, birthDate | WCA ID volitelné, unikátní |
| `Organizer` | id, name, email, phone? | Pořadatel soutěže |
| `Category` | id, name, format | např. 3x3, 2x2, 4x4; formát = „avg5“, „mo3“ |
| `Competition` | id, name, city, startDate, maxCapacity, organizer | FK na Organizer |
| `Registration` | id, competition, competitor, registrationDateTime, status, paid | unikátní dvojice (competition, competitor) |
| `Round` | id, competition, category, roundType, timeLimitMs, numAdvancing | roundType = FIRST / SEMI / FINAL |
| `Solve` | id, round, competitor, attemptNumber, timeMs, penalty | unikátní (round, competitor, attemptNumber); penalty = NONE / PLUS_TWO / DNF |
| `Result` | id, round, competitor, averageTimeMs?, bestTimeMs?, rank? | unikátní (round, competitor); dopočítá se ze `Solve` |
| `User` | id, username, password, role, competitor? | přihlášení; role ADMIN / COMPETITOR |

### 3.2 Zjednodušení datového modelu
- Identifikátory entit → `BIGINT` (případně identity/sequence; rozhodnout
  při implementaci).
- `paid` → `BOOLEAN`.
- `status`, `penalty`, `round_type`, `format` → Java enum + VARCHAR v DB.
- Vynechat `Address`, `Customer`, `Item`, `Order`, `OrderItem` ze šablony.
- `Result` může být odvozený z `Solve`, ale pro demonstraci Data Mapperu
  a Service Layer se ukládá jako samostatná entita.
- Databázi **teď detailně neřešit** — nejdřív platí tento spec; schéma
  se doladí až při implementaci.

## 4. Use case (implementovat alespoň 5)
1. **Přihlášení / odhlášení** – role ADMIN vs COMPETITOR, řízení přístupu.
2. **Správa soutěžících** – vytvoření, editace, výpis; validace WCA ID.
3. **Správa soutěží** – vytvoření soutěže, přiřazení organizátora,
   nastavení kapacity a data.
4. **Registrace soutěžícího na soutěž** – kontrola duplicity, kapacity,
   stavu (PENDING / CONFIRMED / CANCELLED) a zaplacení.
5. **Zadávání časů v kole** – zápis `Solve` (attemptNumber, timeMs,
   penalty), kontrola limitu a rozsahu pokusů.
6. **Výpočet výsledků a pořadí** – best, average (Ao5 / Mo3), DNF,
   rank, postupující (`numAdvancing`).
7. **Prohlížení soutěží, registrací a výsledků** – admin vidí vše,
   competitor jen své registrace/výsledky.

Minimálně 5 z těchto UC musí být funkčních end-to-end (UI → service →
DAO → úložiště).

### 4.1 Doménová pravidla
- Kapacita soutěže: nelze registrovat nad `maxCapacity`.
- Duplicitní registrace stejného soutěžícího na stejnou soutěž = chyba.
- Duplicitní pokus (`round`, `competitor`, `attemptNumber`) = chyba.
- `timeMs` musí být > 0 a ≤ `timeLimitMs` (jinak DNF / odmítnout).
- Penalty: `PLUS_TWO` = +2000 ms; `DNF` se do průměru nezapočítává.
- Average: standardní „trimmed mean“ (u Ao5 odebrat nejlepší a nejhorší),
  DNF řešit podle zvolené politiky; `best` = nejlepší platný čas.
- Pořadí: podle average, při shodě podle best.

## 5. Dva způsoby uložení dat (povinné)
1. **SQL / H2** – stávající DAO + Unit of Work + Identity Map.
2. **Text / CSV** – **funkční** implementace, ne stub.
   - Formát: jedno CSV (nebo TSV) na entitu, hlavička + řádky.
   - Umístění: konfigurovatelné (např. `data/*.csv`).
   - `TextUnitOfWork` řeší commit zápisem souborů (buffer → flush),
     rollback zahodí buffer.
   - Přepínání úložiště přes `IDataConnection` (Strategy / Abstract Factory)
     a konfiguraci (`app.properties`, např. `storage.type=sql|csv`).
   - Cílem je demonstrace vzorů, ne produkční perzistence.

## 6. Architektura a vzory — co zachovat
Vrstvy:
```
presentation (FXML + Controllers)
  → domain (model, service, security, mapper)
  → data (connector, unitofwork, dao, identitymap, entity, db)
```

Povinně zachovat / dokončit tyto vzory:
- **GoF:** Singleton (`Database`), Abstract Factory (`IDataConnection` +
  SQL/CSV connector), Factory Method (`IUnitOfWorkFactory`), Facade
  (`GlobalConnector`), Strategy (SQL vs CSV úložiště), Observer (JavaFX
  listenery + callbacky mezi controllery), MVC.
- **Enterprise:** Unit of Work, Identity Map, Data Mapper, DAO, Service Layer.
- **Hraniční:** DTO / Entity (`data/entity/*`), Dependency Injection
  (konstruktorová injekce DAO do služeb, setterová injekce služeb do
  controllerů).

Každá entita má mít: doménový objekt, `*Entity`, `*Mapper`, `I*Dao`,
SQL implementaci a CSV implementaci.
Služby (`domain/service/*`) obsahují business logiku a neznají SQL/CSV.
Controllery neobsahují SQL ani business pravidla.

## 7. Role a přihlášení
- `Role.ADMIN` — správa soutěží, soutěžících, registrací, zadávání výsledků.
- `Role.COMPETITOR` — registrace na soutěže, prohlížení vlastních
  registrací a výsledků.
- `User` je napojený na `Competitor` (volitelně); admin může být bez něj.
- `CurrentUserContext` je záměrně statický a přistupuje se k němu přímo
  (bez injection) — vědomé rozhodnutí pro single-user desktop aplikaci.
- Hesla: při implementaci zvážit hash; aktuální šablona je plaintext.

## 8. UI
Jedno okno s `TabPane`:
1. **Přihlášení** – login/logout, zobrazení role.
2. **Soutěže** – seznam + vytvoření/úprava (admin).
3. **Registrace** – výběr soutěže a soutěžícího, stav, zaplaceno.
4. **Výsledky** – výběr kola, zadání časů (admin), tabulka výsledků.
5. Volitelně **Soutěžící** – správa competitorů.

Admin vidí management, competitor jen relevantní akce. FXML pro každý tab
+ odpovídající controller.

## 9. Aktuální stav implementace (Fáze A + B + C + D + E, SQL + CSV)
- Doména: `Competitor`, `Organizer`, `Category`, `Competition`,
  `Registration`, `Round`, `Solve`, `Result`, `User`.
- Enumy: `Role`, `RegistrationStatus`, `RoundType`, `Penalty`.
- Služby: `AuthService`, `CompetitorService`, `OrganizerService`,
  `CategoryService`, `CompetitionService`, `RegistrationService`,
  `RoundService`, `SolveService`, `ResultService`.
- DAO: rozhraní `I*Dao` + funkční `*SqlDao` a `*CsvDao` pro všech 9 entit.
- Data: `*Entity`, `*Mapper`, `IdentityMap`, `GlobalConnector`,
  `SQLConnector`, `TextConnector`, `SqlUnitOfWork`, `TextUnitOfWork`,
  `CsvStore`, `CsvTable`, `CsvDataContext`, `CsvSchema`, `CsvStorage`.
- `Storage`: nové SQL schéma (9 tabulek) + seed data. `CsvStorage`
  připraví devět CSV souborů a naplní prázdné tabulky stejnými daty ze
  sdílené třídy `SeedData` (2 organizátoři, 4 soutěžící, 5 kategorií,
  3 soutěže, 6 registrací, 5 kol, 40 pokusů, 8 výsledků, 4 uživatelé).
- UI: jedno okno s pěti funkčními taby:
  - Přihlášení (login/logout, role, navázaný soutěžící),
  - Soutěže (seznam + editace jen ADMIN),
  - Registrace (registrace, duplicita, kapacita, platba, zrušení),
  - Výsledky (výběr kola, tvorba kola, zápis pokusů, výpočet avg5/mo3
    a pořadí; závodník vidí jen své řádky, ale reálné pořadí z celého
    kola ve formátu „X. z N“),
  - Soutěžící (seznam + editace jen ADMIN).
- Testy: `ServiceIntegrationTest` — 8 SQL testů (seed, login + oprávnění,
  registrace, validace pokusů, výpočet avg5, DNF, migrace schématu,
  celý tok od vytvoření soutěžícího po výsledky).
- `CsvServiceIntegrationTest` — 4 CSV testy (seed + hlavičky souborů,
  celý tok s restartem připojení, `TextUnitOfWork` commit s Identity Map,
  rollback bufferu).

### 9.1 Známé problémy a dluhy (řešit v dalších fázích)
- ID se stále generují přes `findAll().stream().max()` — funkční,
  ale neefektivní a závodové.
- `UserSqlDao` nepoužívá Identity Map.
- `CurrentUserContext` je statický záměrně; neřešit jako dluh.
- Hesla jsou plaintext; `AuthService` porovnává přímo.
- Oprávnění se kontrolují v controllerech před voláním služeb; služby
  samotné `requireAdmin()` nevolají (vědomé rozhodnutí pro demo).
- `Storage` a `CsvStorage` používají pevná ID a seedují jen prázdné tabulky.
- CSV úložiště drží celé tabulky v paměti a zapisuje celé soubory; je
  určené pro demonstraci vzorů, ne pro produkční zátěž.
- UI je ověřené na SQL i CSV; výchozí konfigurace zůstává SQL.
- UC15 je pokryté jen úpravou existujícího pokusu, mazání pokusu v UI není.
- Kategorie a organizátoři se používají ze seed dat; samostatná obrazovka
  jejich správy není součástí demonstračního UI.

## 10. Spuštění a konfigurace
- `mvn clean javafx:run`
- Main class: `presentation.HelloApplication`
- `app.properties` v pracovním adresáři:
  - `db.url=jdbc:h2:file:./vis_reservation`
  - `db.user=sa`
  - `db.password=`
  - `storage.type=sql|csv` (výchozí `sql`)
  - `csv.dir=data` (adresář CSV souborů při `storage.type=csv`)
- H2 webová konzole: `http://localhost:8082`.
- Testy: `./mvnw test` (JUnit 5 + surefire 3.5.2).

## 11. Doporučený postup přepisu
1. ✅ Potvrdit a zdokumentovat cílový doménový model + UC (tento soubor).
2. ✅ Připravit doménu: `Competitor`, `Organizer`, `Category`, `Competition`,
   `Registration`, `Round`, `Solve`, `Result`, `User`, enumy.
3. ✅ Připravit `*Entity`, `*Mapper`, DAO rozhraní.
4. ✅ Implementovat SQL DAO + úpravu `Storage` (schéma, seed).
5. ✅ Implementovat CSV DAO + `TextUnitOfWork` (buffer/commit).
6. ✅ Napojit přepínání úložiště (`storage.type`) na funkční CSV.
7. ✅ Služby s business pravidly (registrace, výsledky, oprávnění).
8. ✅ Přepsat FXML + controllery na taby Soutěže / Registrace / Výsledky
   / Soutěžící (funkční na SQL i CSV).
9. ✅ Ověřit ≥5 UC end-to-end na SQL i CSV.
10. ✅ Doplnit testy a aktualizovat AGENTS.md (průběžně).

## 12. Konvence při úpravách
- Držet členění balíčků a názvy (`I*Dao`, `*SqlDao`, `*TextDao`/`*CsvDao`,
  `*Entity`, `*Mapper`, `*Service`, `*Controller`).
- DB přístup do `data/dao`, transakce do `data/unitofwork`, business
  logika do `domain/service`; controllery nesmí psát SQL.
- Nová entita = doména + `*Entity` + `*Mapper` + DAO rozhraní + SQL + CSV
  implementace.
- Při změnách UoW respektovat sdílenou `IdentityMap` a `commit/rollback`.
- UI texty česky, konzistentně s okolím.

## 13. Artefakty a plán práce (dokumentace + kód)

### 13.1 Struktura `doc/` (převzato z referenčního projektu `miruv kod/VIS`)
```
doc/
  main.tex                 # vstupní dokument, \input sections/*
  Makefile                 # Mermaid .mmd -> PDF, tectonic -> main.pdf
  sections/01-vize.tex
  sections/02-funkcni-specifikace.tex
  sections/03-technicka-specifikace.tex
  sections/04-skica-ui.tex
  sections/05-domenovy-model.tex
  sections/06-architektura.tex
  diagrams/*.mmd           # zdroj diagramů
  diagrams/*.pdf           # generovaný výstup
  wireframes/*.png         # wireframy UI (později)
```

### 13.2 Fáze práce
| Fáze | Obsah | Stav |
|------|-------|------|
| **A** | Vize, seznam UC + use case diagramy, první doménový model, technická specifikace | **hotovo (kostra)** |
| **B** | Doména + `*Entity` + `*Mapper` + DAO rozhraní + SQL DAO + UoW + služby, aktualizace diagramu tříd | **hotovo (kostra, bez CSV a UI)** |
| **C** | Vertikální řezy po UC: kód + sekvenční diagram + úprava wireframu | **hotovo (SQL)** |
| **D** | CSV DAO + `TextUnitOfWork`, přepínání úložiště, doplnění architektury | **hotovo (SQL + CSV)** |
| **E** | Finální diagram tříd a komponent, popis architektury, PDF, kontrola konzistence, testy | **hotovo (zdroje; PDF se v prostředí nesestavuje)** |

### 13.3 Pravidla práce s artefakty
- **Spec-first:** Vize, seznam UC a první doménový model vznikají před kódem
  (řídí implementaci).
- **Vertikální řezy:** Po každém UC se doplní sekvenční diagram a případně
  wireframe. Nekreslit vše dopředu.
- **Architektura až na konci:** Diagram komponent a popis vrstev se finalizují,
  až se ustálí balíčky.
- **Commity po UC:** kód + dotčené `.tex` / `.mmd` v jednom commitu, aby
  dokumentace a implementace zůstaly synchronní.
- **Zdroj diagramů:** vždy `.mmd`; PDF je generovaný výstup (needituje se ručně).
- **Nepřebírat z reference:** Spring Boot, PostgreSQL/Redis, Docker a webové UI.
  Náš projekt je JavaFX + H2/CSV.

### 13.4 Build dokumentace
- `make -C doc diagrams` — vygeneruje `diagrams/*.pdf` (vyžaduje `npx` a
  `@mermaid-js/mermaid-cli`).
- `make -C doc` — vygeneruje `doc/main.pdf` (vyžaduje `tectonic`).
- Poznámka: v aktuálním prostředí nejsou `tectonic` ani `npx` nainstalované,
  takže PDF zatím nelze sestavit; zdroje jsou připravené.

### 13.5 Stav Fáze A
Hotovo:
- `doc/main.tex`, `doc/Makefile`.
- `doc/sections/01-vize.tex` — vize a rozsah.
- `doc/sections/02-funkcni-specifikace.tex` — 19 procesů, 4 use case diagramy,
  detailní popis UC01, UC02, UC06, UC09, UC10, UC14, UC16, UC17 a doménová pravidla.
- `doc/sections/03-technicka-specifikace.tex` — první doménový model,
  pravidla, zjednodušení datového modelu, technologie a postupy.
- `doc/sections/04-skica-ui.tex`, `05-domenovy-model.tex`, `06-architektura.tex`
  — připravené placeholdery pro další fáze.
- `doc/diagrams/` — `domena-prvni-model.mmd`, `ucty.mmd`, `souteze.mmd`,
  `registrace.mmd`, `vysledky.mmd`.

Následuje Fáze B (doména a datová kostra).

### 13.6 Stav Fáze B
Hotovo:
- Doména 9 entit + enumy `Role`, `RegistrationStatus`, `RoundType`,
  `Penalty`, pomocné metody (`Solve.getFinalTimeMs`, `User.isAdmin`, ...).
- `data/entity/*Entity` a `domain/mapper/*Mapper` pro všech 9 entit.
- DAO rozhraní `I*Dao` + SQL implementace `*SqlDao` (MERGE = insert/update).
- `SQLConnector`, `GlobalConnector` (Facade), `TextConnector` (kostra).
- `SqlUnitOfWork` se sdílenou `IdentityMap`; `TextUnitOfWork` připraven.
- Služby s business pravidly:
  - `RegistrationService` — duplicita, kapacita, potvrzení platby, zrušení,
  - `SolveService` — duplicita pokusu, kladný čas, limit kola,
  - `ResultService` — best, avg5/mo3, DNF, pořadí,
  - `AuthService` — login/logout + `requireAdmin()` / `requireLoggedIn()`,
  - CRUD služby pro organizátory, kategorie, soutěže, kola, soutěžící.
- `Storage` — nové schéma, migrace staré šablony, seed data.
- `AppConfig` — `storage.type=sql|csv`.
- UI: funkční login, placeholdery pro další taby.
- Testy: `src/test/java/.../ServiceIntegrationTest.java` (7 testů, prochází).

Následuje Fáze C (vertikální řezy UC + funkční UI).

### 13.7 Stav Fáze C
Hotovo:
- Funkční JavaFX UI s pěti taby: Přihlášení, Soutěže, Registrace,
  Výsledky, Soutěžící. FXML + controller pro každý tab.
- `HelloApplication` vytváří všechny služby jednou a injection je předává
  controllerům; po přihlášení/odhlášení a při přepnutí tabu se data obnoví
  (Observer callback + listener na `TabPane`).
- Role:
  - ADMIN vidí editační formuláře a potvrzování plateb,
  - COMPETITOR se registruje sám, vidí jen své registrace, pokusy a
    výsledky; editační formuláře se skrývají.
- UC end-to-end na SQL:
  1. přihlášení / odhlášení a řízení přístupu,
  2. správa soutěžících,
  3. správa soutěží (včetně organizátora, kapacity a zakládání kol),
  4. registrace soutěžícího (duplicita, kapacita, platba, zrušení),
  5. zadávání pokusů v kole (limit, penalizace, duplicita),
  6. výpočet výsledků a pořadí (avg5/mo3, DNF).
- Sekvenční diagramy:
  - `doc/diagrams/sekvence-prihlaseni.mmd`,
  - `doc/diagrams/sekvence-registrace.mmd`,
  - `doc/diagrams/sekvence-pokus.mmd`,
  - `doc/diagrams/sekvence-vysledky.mmd`.
- `doc/sections/04-skica-ui.tex` — textové wireframy a popis chování UI.
- `doc/sections/05-domenovy-model.tex` — sekvenční diagramy + seznam vzorů.
- `doc/sections/06-architektura.tex` — aktuální popis vrstev a napojení
  controllerů (finální diagram komponent zůstává na Fázi E).
- Testy: 8 testů, včetně celého toku vytvoření soutěžícího, soutěže, kola,
  registrace, pěti pokusů a výpočtu výsledku.

Ověřeno:
- `./mvnw -q -DskipTests compile` — prochází.
- `./mvnw test` — 8 testů, 0 failures.
- `timeout 45 ./mvnw -q javafx:run` — aplikace se spustí, FXML se načte,
  H2 webová konzole naběhne na `http://127.0.0.1:8082`.

Následuje Fáze D (CSV DAO + `TextUnitOfWork` + přepínání úložiště).

### 13.8 Stav Fáze D
Hotovo:
- CSV vrstva v balíčku `data/csv`:
  - `CsvUtil` — parsování a escapování hodnot,
  - `CsvSchema` — názvy souborů a hlavičky,
  - `CsvTable` — jedna tabulka v paměti, atomický zápis,
  - `CsvStore` — sdílený přístup k souborům, přímý i bufferovaný režim,
  - `CsvValues` — převody textu na čísla, data a enumy,
  - `CsvDataContext` — sdílený kontext DAO a Identity Map.
- Devět funkčních `*CsvDao` implementací (`OrganizerCsvDao` až
  `UserCsvDao`) se stejným rozhraním jako SQL varianty.
- `TextConnector` je plnohodnotná Abstract Factory pro CSV DAO;
  `TextUnitOfWork` zapisuje při `commit()` a při `rollback()` zahodí buffer.
  Identity Map je předávána i CSV DAO.
- `CsvStorage` vytvoří devět souborů s hlavičkami a naplní prázdné tabulky
  daty ze sdílené `SeedData`. Existující data se nepřepisují.
- `HelloApplication` volí úložiště podle `storage.type`:
  - `sql` — H2, schéma, migrace, seed a webová konzole,
  - `csv` — adresář z `csv.dir` (výchozí `data`), soubory a seed.
- `AppConfig` nově čte `csv.dir`; `app.properties` ho obsahuje.
- Testy: `CsvServiceIntegrationTest` — 4 testy:
  1. seed data a hlavičky všech devíti CSV souborů,
  2. celý tok (soutěžící → soutěž → kolo → registrace → pokusy →
     výsledky) a ověření po novém připojení (simulace restartu),
  3. `TextUnitOfWork` — buffer před commitem, commit a Identity Map,
  4. `TextUnitOfWork` — rollback zahodí změny.
- Dokumentace: `doc/sections/03-technicka-specifikace.tex` a
  `doc/sections/06-architektura.tex` popisují CSV úložiště a přepínání.

Ověřeno:
- `./mvnw clean test` — 12 testů, 0 failures.
- `timeout 35 ./mvnw -q javafx:run` s `storage.type=csv` — aplikace se
  spustí, vytvoří `data/*.csv`, FXML se načte a nejsou žádné chyby.
- Následně vráceno `storage.type=sql` jako výchozí konfigurace.

Následuje Fáze E (finální diagramy, popis architektury, PDF, kontrola
konzistence).

### 13.9 Stav Fáze E
Hotovo:
- Finální statický diagram tříd:
  `doc/diagrams/domenovy-model-final.mmd` — devět entit, čtyři enumy,
  vztahy a unikátní omezení; vložen do `05-domenovy-model.tex`.
- Diagram komponent:
  `doc/diagrams/komponenty.mmd` — prezentační, doménová a datová vrstva,
  `GlobalConnector`, `IDataConnection`, SQL/CSV DAO, Unit of Work,
  Identity Map a obě úložiště; vložen do `06-architektura.tex`.
- Diagramy aktivit:
  - `doc/diagrams/aktivita-prihlaseni.mmd`,
  - `doc/diagrams/aktivita-soutez.mmd`,
  - `doc/diagrams/aktivita-registrace.mmd`,
  - `doc/diagrams/aktivita-zapis-pokusu.mmd`,
  - `doc/diagrams/aktivita-vysledky.mmd`.
  Vloženy do `02-funkcni-specifikace.tex` spolu s mapováním
  implementovaných UC.
- Kontrola konzistence:
  - UC14 popisuje zadání času v sekundách s převodem na milisekundy,
  - UC17 zmiňuje reálné pořadí ,,X. z N`` i pro filtrovaný pohled
    soutěžícího,
  - wireframe soutěžících odpovídá seed datům,
  - `./mvnw` nahrazuje holé `mvn` v technické specifikaci,
  - dokumentace přiznává, že UC15 je jen částečné a UC18/UC19 nemají
    samostatnou obrazovku.
- `AGENTS.md` aktualizován na stav Fáze E.

Ověřeno:
- `./mvnw clean test` — 12 testů, 0 failures.
- Všechny FXML `fx:id` a handlery odpovídají controllerům.
- PDF se v tomto prostředí nesestavuje (chybí `tectonic` a `npx`);
  zdroje `.tex` a `.mmd` jsou připravené.

Projekt je ve stavu, kdy zdroje dokumentace i implementace odpovídají
sobě. Zbývá pouze případný commit a volitelné odstranění technických
dluhů uvedených v sekci 9.1.
