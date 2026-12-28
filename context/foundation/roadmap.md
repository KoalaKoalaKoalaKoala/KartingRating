---
project: KartingRating
version: 1
status: draft
created: 2026-10-26
updated: 2026-10-26
prd_version: 1
main_goal: low-complexity
top_blocker: motivation
milestone_id: first-season-ranking
milestone_seq: 1
milestone_status: open
---

# Roadmap: KartingRating

> Derived from `context/foundation/prd.md` (v1) + auto-researched codebase baseline.
> Edit-in-place; the next milestone continues this file. Archive only when an independent roadmap replaces it.
> Slices below are listed in dependency order. The "At a glance" table is the index.

## Milestone

**M-1: Pierwszy ranking sezonu** — Status: open

- **Intent:** Admin wpisuje wyniki Grand Prix z papierowej kartki, a zalogowani uczestnicy widzą poprawne tabele sezonu (główną, a potem bonusy, frekwencję, progres i ELO) pod publicznym adresem aplikacji.
- **Source materials:** `context/foundation/prd.md` (v1)
- **Done when:** every F-NN and S-NN below is `done`.
- **Scope anchors:** FR-001–FR-008, US-01, NFR (dane niewidoczne dla niezalogowanych; ranking < 2 s), Access Control, Business Logic (4 tabele).

## Vision recap

Po wyjazdach na gokarty nie widać progresu ani regresu kierowcy między Grand Prix (trening → kwalifikacje → wyścig). Wyniki zostają na papierowej kartce, a punkty nie są dziś liczone. Aplikacja ma być „fajnym rozwinięciem wyjazdów” dla grupy około 10 znajomych: admin wpisuje wyniki, uczestnicy widzą kilka równoległych tabel sezonu, w tym taką, w której osoba z niepełną frekwencją też może wypaść wysoko. Dodatkowy cel autora to nauczyć się samodzielnie budować aplikację end-to-end i rozumieć powstający kod.

Sekwencjonowanie: cel `low-complexity` oznacza małe kawałki, każdy zrozumiały w jeden wieczór. Główne ryzyko to `motivation`: poprzednia próba (arkusz) upadła, bo nie została dokończona. Dlatego po każdym slice'ie ma działać publiczny adres, który można pokazać grupie.

## North star

**S-04: Zalogowany uczestnik widzi tabelę główną sezonu z punktami** — wprost podstawowe kryterium sukcesu z PRD. Gdy to działa, reszta tabel to warianty tej samej ścieżki.

> „North star” (gwiazda przewodnia) oznacza tu najmniejszy przepływ od początku do końca (wpisanie danych, logika, ekran), którego dostarczenie dowodzi, że produkt działa. Stoi tak wcześnie, jak pozwalają zależności, bo wszystko inne ma sens dopiero wtedy, gdy on działa.

## At a glance

| ID   | Change ID                | Outcome (user can …)                                                               | Prerequisites    | PRD refs                                   | Status   |
| ---- | ------------------------ | ---------------------------------------------------------------------------------- | ---------------- | ------------------------------------------ | -------- |
| F-01 | first-production-deploy  | (foundation) aplikacja działa na produkcji z bazą i wdraża się sama po merge'u      | —                | NFR: ranking < 2 s                         | ready    |
| F-02 | results-backup           | (foundation) wyniki mają regularną kopię zapasową z przetestowanym odtworzeniem     | F-01             | Guardrail: poprawność punktów              | proposed |
| S-01 | admin-login              | admin loguje się e-mailem i hasłem; niezalogowany nie widzi żadnych danych          | F-01             | FR-001, NFR: dane niewidoczne dla niezalog. | proposed |
| S-02 | grand-prix-race-results  | admin tworzy GP w sezonie i wpisuje pozycje z wyścigu                               | S-01             | FR-003, FR-004, US-01                      | proposed |
| S-03 | participant-accounts     | admin tworzy/aktywuje konta; uczestnik loguje się bez dostępu do funkcji admina     | S-01             | FR-002, FR-006                             | proposed |
| S-04 | season-main-table        | uczestnik widzi tabelę główną sezonu z punktami                                     | S-02, S-03, F-02 | FR-005, FR-006, US-01                      | blocked  |
| S-05 | edit-delete-results      | admin poprawia lub usuwa błędnie wpisany wynik                                      | S-02             | FR-007                                     | proposed |
| S-06 | bonus-table              | admin wpisuje trening i kwalifikacje; uczestnik widzi tabelę bonusów                | S-04             | FR-004, FR-005                             | blocked  |
| S-07 | attendance-fairness-table | uczestnik widzi tabelę frekwencji (średnia punktów na start)                       | S-04             | FR-005                                     | blocked  |
| S-08 | driver-progress          | uczestnik widzi swój progres między Grand Prix                                      | S-04             | FR-008                                     | proposed |
| S-09 | elo-table                | uczestnik widzi tabelę w stylu ELO                                                  | S-04             | FR-005                                     | blocked  |

## Streams

Navigation aid — groups items that share a Prerequisites chain. Canonical ordering still lives in the dependency graph below; this table is the proposed reading order across parallel tracks.

| Stream | Theme                   | Chain                                   | Note                                                                       |
| ------ | ----------------------- | --------------------------------------- | -------------------------------------------------------------------------- |
| A      | Pierwszy ranking        | `F-01` → `S-01` → `S-02` → `S-04`       | Najkrótsza ścieżka do celu; każdy krok jest od razu widoczny na produkcji. |
| B      | Konta i bezpieczeństwo  | `S-03` ∥ `F-02`                         | Oba łączą się ze strumieniem A w `S-04`.                                   |
| C      | Kolejne tabele          | `S-06` ∥ `S-07` ∥ `S-08` ∥ `S-09`       | Równoległe po `S-04`; ELO na końcu z wyboru autora, nie z zależności.      |
| D      | Korekty wyników         | `S-05`                                  | Samodzielny po `S-02`; może iść w dowolnym momencie.                       |

## Baseline

What's already in place in the codebase as of `2026-10-26` (auto-researched + user-confirmed).
Foundations below assume these are present and do NOT re-scaffold them.

- **Frontend:** absent — brak szablonów i zasobów statycznych; wybór frontendu otwarty (`tech-stack.md`).
- **Backend / API:** partial — szkielet Spring Boot 4.1.1 (webmvc), tylko `KartingRatingApplication.java`, brak kontrolerów.
- **Data:** absent — brak JPA, sterownika i migracji w `pom.xml` (zaplanowane w `context/deployment/deploy-plan.md`, faza 2).
- **Auth:** absent — brak modułu bezpieczeństwa i konfiguracji logowania.
- **Deploy / infra:** partial — konto Fly (region `fra`) i projekt Neon gotowe (`deploy-plan.md`, fazy 0–1); brak Dockerfile, `fly.toml` i `.github/`.
- **Observability:** absent — brak endpointu health (zaplanowany w `deploy-plan.md`).

## Foundations

### F-01: Pierwszy deploy na produkcję

- **Outcome:** (foundation) aplikacja działa pod publicznym adresem, łączy się z bazą, uruchamia migracje, deploy przechodzi przez health check i odpala się automatycznie po merge'u do `main`.
- **Change ID:** first-production-deploy
- **PRD refs:** NFR: ranking ładuje się < 2 s; `infrastructure.md`; `deploy-plan.md` fazy 2–8
- **Unlocks:** S-01 (pierwszy slice od razu na produkcji); ścieżka weryfikacji „każdy slice sprawdzony pod publicznym adresem”, co przeciwdziała ryzyku motywacji
- **Prerequisites:** konto Fly i projekt Neon (gotowe)
- **Parallel with:** —
- **Blockers:** —
- **Unknowns:** —
- **Risk:** Idzie pierwszy, bo przy głównym ryzyku `motivation` widoczny adres po każdym kroku jest wart więcej niż lokalne demo. Zakres: tylko minimalna migracja bazowa, bez modelu domeny. Ryzyko: zimny start JVM i usypianie Neon (opisane w `infrastructure.md`).
- **Status:** ready

### F-02: Kopia zapasowa wyników

- **Outcome:** (foundation) baza produkcyjna ma regularny zrzut przechowywany poza Neon, a odtworzenie zostało raz przećwiczone.
- **Change ID:** results-backup
- **PRD refs:** Guardrail: poprawność liczenia punktów (ponowna weryfikacja wymaga surowych wyników); `deploy-plan.md` follow-up
- **Unlocks:** S-04 (pierwsze prawdziwe GP wpisane i pokazane uczestnikom)
- **Prerequisites:** F-01
- **Parallel with:** S-01, S-02, S-03, S-05
- **Blockers:** —
- **Unknowns:** —
- **Risk:** Musi być gotowy, zanim trafią tu prawdziwe wyniki: darmowy Neon ma tylko 6-godzinne okno odtwarzania, a utrata danych uniemożliwia sprawdzenie punktacji.
- **Status:** proposed

## Slices

### S-01: Logowanie admina

- **Outcome:** admin loguje się e-mailem i hasłem; niezalogowany użytkownik widzi tylko ekran logowania.
- **Change ID:** admin-login
- **PRD refs:** FR-001, NFR: dane wyników niewidoczne dla niezalogowanych, Access Control
- **Prerequisites:** F-01
- **Parallel with:** F-02
- **Blockers:** —
- **Unknowns:**
  - Jak powstaje pierwsze konto admina na produkcji (np. z sekretu przy starcie)? — Owner: user. Block: no.
- **Risk:** Pierwszy kontakt z bezpieczeństwem aplikacji, w osobnym slice'ie, żeby dało się go zrozumieć bez logiki domeny.
- **Status:** proposed

### S-02: Grand Prix i wyniki wyścigu

- **Outcome:** admin tworzy Grand Prix w jedynym sezonie, dodaje startujących (także w trakcie GP) i wpisuje ich pozycje z wyścigu.
- **Change ID:** grand-prix-race-results
- **PRD refs:** FR-003, FR-004, US-01
- **Prerequisites:** S-01
- **Parallel with:** S-03, F-02
- **Blockers:** —
- **Unknowns:**
  - Czy kierowca w wynikach musi mieć konto uczestnika, czy może być wpis bez konta (np. gość)? — Owner: user. Block: no.
- **Risk:** Tylko pozycje z wyścigu (wystarczą do tabeli głównej); trening i kwalifikacje dochodzą w S-06, żeby slice był mały.
- **Status:** proposed

### S-03: Konta uczestników

- **Outcome:** admin tworzy i aktywuje konta uczestników; uczestnik się loguje, ale nie ma dostępu do wpisywania wyników ani zarządzania kontami.
- **Change ID:** participant-accounts
- **PRD refs:** FR-002, FR-006, Guardrail: uczestnik nie edytuje wyników ani nie zatwierdza kont
- **Prerequisites:** S-01
- **Parallel with:** S-02, S-05, F-02
- **Blockers:** —
- **Unknowns:** —
- **Risk:** Tu powstaje rozdział ról; slice musi zawierać testy, że uczestnik nie dostanie się do funkcji admina.
- **Status:** proposed

### S-04: Tabela główna sezonu (north star)

- **Outcome:** zalogowany uczestnik widzi tabelę główną sezonu z punktami za pozycję w wyścigu, zsumowanymi za sezon.
- **Change ID:** season-main-table
- **PRD refs:** FR-005, FR-006, US-01, NFR: ranking < 2 s
- **Prerequisites:** S-02, S-03, F-02
- **Parallel with:** S-05
- **Blockers:** —
- **Unknowns:**
  - Co dokładnie widzi uczestnik w rankingu po wpisaniu wyniku (brakujące „Then” w US-01, Otwarte pytanie 2)? — Owner: user. Block: yes.
  - Czy skala 25-18-15-12-10-8-6-4-2-1 jest przyjęta (Otwarte pytanie 3)? — Owner: user. Block: yes.
- **Risk:** Strażnik poprawności punktów: logika wymaga testów na archiwalnych kartkach z wynikami. Bez rozstrzygnięcia skali nie wiadomo, co znaczy „poprawnie”.
- **Status:** blocked

### S-05: Edycja i usuwanie wyników

- **Outcome:** admin poprawia lub usuwa błędnie wpisany wynik, a tabele pokazują poprawione wartości.
- **Change ID:** edit-delete-results
- **PRD refs:** FR-007
- **Prerequisites:** S-02
- **Parallel with:** S-03, S-04, F-02
- **Blockers:** —
- **Unknowns:** —
- **Risk:** Niezależny od tabel; przy błędzie na kartce bez niego jedynym wyjściem jest ręczna zmiana w bazie.
- **Status:** proposed

### S-06: Tabela bonusów

- **Outcome:** admin wpisuje wyniki treningu i kwalifikacji, a uczestnik widzi tabelę bonusów (najszybszy w każdej sesji, zysk pozycji od kwalifikacji do mety).
- **Change ID:** bonus-table
- **PRD refs:** FR-004, FR-005
- **Prerequisites:** S-04
- **Parallel with:** S-05, S-07, S-08
- **Blockers:** —
- **Unknowns:**
  - Czy zasady bonusów (+1 za najszybszego w sesji, +2 za każdą zyskaną pozycję) są przyjęte (Otwarte pytanie 3)? — Owner: user. Block: yes.
  - Czy kartka z toru podaje czasy okrążeń, czy tylko pozycje (od tego zależy „najszybszy”)? — Owner: user. Block: no.
- **Risk:** Rozszerza wpisywanie wyników o dwie sesje; robione po tabeli głównej, żeby nie poszerzać north star.
- **Status:** blocked

### S-07: Tabela frekwencji

- **Outcome:** uczestnik widzi tabelę frekwencji (średnia punktów z tabeli głównej na start), w której nieobecność nie obniża wyniku.
- **Change ID:** attendance-fairness-table
- **PRD refs:** FR-005
- **Prerequisites:** S-04
- **Parallel with:** S-05, S-06, S-08
- **Blockers:** —
- **Unknowns:**
  - Czy próg 3 startów do pojawienia się w tabeli jest przyjęty (Otwarte pytanie 3)? — Owner: user. Block: yes.
- **Risk:** Najmniejsza z dodatkowych tabel, bo bazuje wprost na punktach z S-04.
- **Status:** blocked

### S-08: Progres kierowcy

- **Outcome:** uczestnik widzi swój progres między kolejnymi Grand Prix.
- **Change ID:** driver-progress
- **PRD refs:** FR-008
- **Prerequisites:** S-04
- **Parallel with:** S-05, S-06, S-07, S-09
- **Blockers:** —
- **Unknowns:**
  - Co pokazuje progres: pozycje, punkty czy (po S-09) zmianę ELO? — Owner: user. Block: no.
- **Risk:** Wymaganie „nice-to-have”, ale to drugorzędne kryterium sukcesu i główny ból z Wizji, więc zostaje w tym milestone'ie.
- **Status:** proposed

### S-09: Tabela ELO

- **Outcome:** uczestnik widzi tabelę w stylu ELO (start 1000, porównanie z każdym rywalem w wyścigu), w której pokonanie silniejszych daje więcej.
- **Change ID:** elo-table
- **PRD refs:** FR-005
- **Prerequisites:** S-04
- **Parallel with:** S-05, S-06, S-07, S-08
- **Blockers:** —
- **Unknowns:**
  - Czy K = 32 i porównanie parami są przyjęte (Otwarte pytanie 3)? — Owner: user. Block: yes.
- **Risk:** Najbardziej złożona logika; świadomie ostatnia (decyzja autora: „ma się pojawić, niekoniecznie na początku”).
- **Status:** blocked

## Backlog Handoff

| Roadmap ID | Change ID                 | Suggested issue title                          | Ready for `/10x-plan` | Notes |
| ---------- | ------------------------- | ---------------------------------------------- | --------------------- | ----- |
| F-01       | first-production-deploy   | Pierwszy deploy na Fly.io z Neon i auto-deployem | yes                  | Run `/10x-plan first-production-deploy`; szczegóły w `deploy-plan.md` |
| F-02       | results-backup            | Kopia zapasowa bazy i test odtworzenia         | no                    | Po F-01 |
| S-01       | admin-login               | Logowanie admina; dane ukryte przed niezalogowanymi | no                | Po F-01 |
| S-02       | grand-prix-race-results   | Tworzenie GP i wpisywanie pozycji z wyścigu    | no                    | Po S-01 |
| S-03       | participant-accounts      | Konta uczestników i rozdział ról               | no                    | Po S-01 |
| S-04       | season-main-table         | Tabela główna sezonu dla uczestników           | no                    | Zablokowane: Otwarte pytania 2 i 3 |
| S-05       | edit-delete-results       | Edycja i usuwanie wyników przez admina         | no                    | Po S-02 |
| S-06       | bonus-table               | Tabela bonusów (trening, kwalifikacje, zysk pozycji) | no              | Zablokowane: Otwarte pytanie 3 |
| S-07       | attendance-fairness-table | Tabela frekwencji (średnia na start)           | no                    | Zablokowane: Otwarte pytanie 3 |
| S-08       | driver-progress           | Widok progresu kierowcy między GP              | no                    | Po S-04 |
| S-09       | elo-table                 | Tabela w stylu ELO                             | no                    | Zablokowane: Otwarte pytanie 3 |

## Open Roadmap Questions

1. **US-01 „Then”: co uczestnik widzi w rankingu po wpisaniu wyniku?** — Owner: użytkownik. Block: S-04.
2. **Czy proponowane zasady punktacji (skala, bonusy, K=32, próg 3 startów) są akceptowane?** Zweryfikować na archiwalnych wynikach. — Owner: użytkownik. Block: S-04, S-06, S-07, S-09.
3. **W jakiej kolejności wdrażać tabele?** Roadmapa przyjmuje: najpierw główna, ELO na końcu. Kolejność S-06/S-07/S-08 jest dowolna (równoległe). — Owner: użytkownik. Block: —.
4. **Ile godzin tygodniowo jest dostępne i jaki frontend?** Frontend rozstrzyga `/10x-plan` dla S-01. — Owner: użytkownik. Block: —.
5. **Jak zmieniłaby się reguła punktacji przy 100× większej skali?** Niski priorytet. — Owner: użytkownik. Block: —.
6. **Czy 2026-12-06 jest twardym terminem?** — Owner: użytkownik. Block: roadmap-wide (przy twardym terminie S-08 i S-09 mogą trafić do Parked).

## Parked

- **Import wyników ze zdjęcia tabeli (OCR/AI)** — Why parked: PRD §Non-Goals, opcjonalny dodatek po MVP.
- **Samorejestracja z akceptacją admina i zapisy na wyścigi** — Why parked: PRD §Non-Goals, v2.
- **Tworzenie wielu sezonów** — Why parked: PRD §Non-Goals, v2 (v1: jeden sezon na sztywno).
- **Aplikacja mobilna / natywna** — Why parked: PRD §Non-Goals.

## Milestone History

## Done
