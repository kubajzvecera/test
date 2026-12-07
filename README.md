# Systém pro organizaci speedcubingových soutěží (VIS)

Desktopová aplikace v **Java 17** a **JavaFX 21** pro správu speedcubingových soutěží, soutěžících, registrací, kol, pokusů a výsledků. Podporuje dvě přepínatelná úložiště dat: relační databázi **H2 (SQL)** a textové **CSV soubory**.

## Spuštění a testy

```bash
# Spuštění aplikace
./mvnw clean javafx:run

# Spuštění integračních testů (SQL i CSV)
./mvnw test
```

### Konfigurace (`app.properties`)
* `storage.type=sql` nebo `csv` — výběr aktivního úložiště (výchozí `sql`).
* `db.url`, `db.user`, `db.password` — připojení k H2 databázi (H2 webová konzole běží na `http://localhost:8082`).
* `csv.dir=data` — adresář pro CSV soubory při `storage.type=csv`.

### Ukázkové účty
* **ADMIN:** `admin` / `admin`
* **COMPETITOR:** `jan` / `jan`, `petra` / `petra`, `tomas` / `tomas`

## Architektura vrstev

```text
presentation (FXML + Controllers)
  └──► domain (model, service, mapper, security)
         └──► data (dao, entity, connector, unitofwork, identitymap, db, csv)
```

Controllery neobsahují SQL ani business pravidla; doménové služby pracují výhradně přes rozhraní `I*Dao` a neznají konkrétní úložiště.

## Použité návrhové vzory

### GoF vzory
| Vzor | Kde v projektu | Účel |
|------|----------------|------|
| **Singleton** | `Database` | Drží jednu sdílenou instanci připojení k databázi H2. |
| **Abstract Factory** | `IDataConnection`, `SQLConnector`, `TextConnector` | Vytváří vzájemně kompatibilní rodiny DAO buď pro SQL, nebo pro CSV. |
| **Factory Method** | `IUnitOfWorkFactory`, `SqlUnitOfWorkFactory`, `TextUnitOfWorkFactory` | Rozhoduje o vytvoření správné implementace Unit of Work. |
| **Facade** | `GlobalConnector` | Poskytuje jednotný vstupní bod pro vytváření DAO a služeb a skrývá detaily datové vrstvy před UI. |
| **Strategy** | Přepínání `SQLConnector` / `TextConnector` přes `storage.type` | Výměnná strategie ukládání dat (SQL vs. CSV) bez zásahu do doménových služeb a UI. |
| **Observer** | Callback v `LoginController` + JavaFX listenery na `TabPane` a tabulkách | Po přihlášení, odhlášení nebo přepnutí záložky automaticky obnoví data a oprávnění v ostatních obrazovkách. |
| **MVC** | `*.fxml` (View), `*Controller` (Controller), `domain/*` (Model) | Oddělení uživatelského rozhraní, řízení událostí a doménových dat. |

### Enterprise (architektonické) vzory
| Vzor | Kde v projektu | Účel |
|------|----------------|------|
| **Service Layer** | `domain/service/*Service` (`RegistrationService`, `SolveService`, `ResultService`…) | Soustřeďuje doménová pravidla (kapacita, duplicity, limity pokusů, výpočet `avg5`/`mo3` a pořadí). |
| **DAO** | `I*Dao`, `*SqlDao`, `*CsvDao` | Odděluje doménovou logiku od konkrétního způsobu přístupu k datům (SQL / CSV). |
| **Data Mapper** | `domain/mapper/*Mapper` | Převádí doménové objekty na přenosové datové entity (`*Entity`) a zpět. |
| **Unit of Work** | `IUnitOfWork`, `SqlUnitOfWork`, `TextUnitOfWork` | Sdružuje změny do jedné transakce a řeší `commit()` a `rollback()` (v SQL přes JDBC transakci, v CSV přes buffer a znovunačtení souborů). |
| **Identity Map** | `IdentityMap` | Uchovává načtené entity podle ID v rámci jednotky práce a zabraňuje duplicitním instancím téhož záznamu v paměti. |

### Další použité principy
| Princip / vzor | Kde v projektu | Účel |
|----------------|----------------|------|
| **DTO / Data Entity** | `data/entity/*Entity` | Ploché objekty s cizími klíči pro přenos dat mezi úložištěm a mappery. |
| **Dependency Injection** | `HelloApplication` | Konstruktorová injekce `I*Dao` do služeb a setterová injekce služeb (`setServices`) do controllerů. |

## Dokumentace

Kompletní dokumentace (vize, funkční a technická specifikace, wireframy, doménový model a architektura) je v adresáři `doc/`:
* Finální PDF: `doc/main.pdf`
* Zdroje LaTeX a Mermaid diagramů: `doc/main.tex`, `doc/sections/`, `doc/diagrams/`, `doc/wireframes/`
* Sestavení: `make -C doc diagrams` a `make -C doc`
