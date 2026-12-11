# ♟️ Meine eigene Schach-Engine in Java

Ich baue eine eigene Schach-Engine, von Grund auf und **jede Zeile Code selbst geschrieben**.

Das Ziel ist nicht, Stockfish zu schlagen. Ich will **verstehen**, wie eine Schach-Engine und ein neuronales Netz wirklich funktionieren: von der ersten Zufallsfigur bis zu einem eigenen, selbst trainierten neuronalen Netz.

- **Sprache:** Java 25 (Temurin), Maven
- **Einzige Bibliothek:** [chesslib](https://github.com/bhlangonijr/chesslib) für Brett, Regeln und Zuggenerierung
- **Alles andere ist selbst gebaut:** Spieler, Suche, Bewertung, neuronales Netz, Training, Analyse und Turniere
- **Gestartet:** 29. Oktober 2026

---

## 📌 Aktueller Stand (Dezember 2026)

| Bereich | Stand |
|---|---|
| Klassische Suche (Alpha-Beta + Ruhesuche) | ✅ funktioniert |
| Eigenes neuronales Netz (773 → 32 → 32 → 1) | ✅ selbst programmiert, Speichern und Laden in eigenem Dateiformat |
| Training mit Evolution | ✅ abgeschlossen, über 5500 Generationen |
| **Backpropagation, selbst geschrieben** | ✅ funktioniert, mit Messung überprüft |
| **Überwachtes Lernen mit eigenen Trainingsdaten** | ✅ Netz + Suche spielt jetzt **mindestens gleich gut** wie die Material-Suche |
| «Schüler wird Lehrer»: das Netz erzeugt seine eigenen Trainingsdaten | 🔄 läuft gerade (automatisch) |
| UCI-Protokoll und Elo-Messung gegen Stockfish | 🔜 geplant |

---

## 🗂️ Aufbau des Projekts

```
src/main/java/ch/nils/
├── players/            Alle Spieler (jeder Spieler wählt einen Zug)
│   ├── Player.java                        abstrakte Oberklasse
│   ├── RandomPlayer.java                  zieht zufällig
│   ├── AlphaBetaV6Player.java             Alpha-Beta mit Zugsortierung
│   ├── ExtendAslongTakingV1Player.java    Alpha-Beta + Ruhesuche (Schlagzüge)
│   ├── TimeV1Player.java                  denkt so tief, wie die Zeit reicht
│   ├── NNExtendAslongTakingV1Player.java  Suche mit meinem neuronalen Netz als Bewertung
│   ├── NnTimeV1Player.java                Netz-Suche mit Zeitlimit
│   ├── NnAlphaBetaV6Player.java           Alpha-Beta mit Netz-Bewertung
│   ├── ManuelPlayer.java                  ich selbst spiele über die Konsole
│   └── archive/                           ältere Versionen (Material, AlphaBeta V1–V5, NNPlayer)
├── nn/                 Neuronales Netz
│   ├── NeuralNetwork.java                 Netz, Vorwärtsrechnen, Mutation, Speichern/Laden
│   ├── BoardAsNumber.java                 wandelt ein Schachbrett in 773 Zahlen um
│   ├── NnTrainer.java                     überwachtes Lernen: Daten erzeugen, trainieren, Lehrer wechseln
│   └── EvolutionTrainer.java              das alte Evolutions-Training
├── tools/
│   ├── Bewertung.java                     Materialbewertung
│   ├── Partie.java                        lässt zwei Spieler gegeneinander spielen
│   └── Analyzer.java                      wertet alle gespeicherten Netze als CSV aus
├── Tournier.java                          Turnier: jeder gegen jeden
└── Main.java                              Tests zwischen zwei Spielern
```

- `Models/allDiffrentLayers/` enthält die Netze aus dem Evolutions-Training, sortiert nach Netzgrösse und Generation.
- `Models/modernModelStandart/` enthält das Netz aus dem überwachten Lernen (den aktuellen «Lehrer») und eine laufende Kopie mit dem neusten Trainingsstand.
- `AutoTestergebnisse.csv` enthält jedes Testspiel mit Datum, Spielern, Siegen, Remis und Zeit. Es wird automatisch gespeichert.

---

## 🧭 Der Weg, Schritt für Schritt

### 1. Der Anfang: Ein Spieler, der zufällig zieht (29. Oktober)

Am ersten Tag habe ich die Grundlage gebaut:
- eine abstrakte Klasse `Player`, damit jeder Spieler gleich funktioniert («gib mir die Stellung, ich gebe dir einen Zug»)
- den `RandomPlayer`, der einfach einen zufälligen legalen Zug spielt
- die Klasse `Partie`, die zwei Spieler beliebig viele Partien gegeneinander spielen lässt und zählt, wer gewinnt

Danach kam der erste «denkende» Spieler, der **Material Player**: Er zählt die Figuren (Bauer 100, Springer 320, Läufer 330, Turm 500, Dame 900) und spielt den Zug, nach dem er am meisten Material hat. Er schlägt den Zufallsspieler fast immer.

### 2. Vorausdenken: Minimax und Alpha-Beta (30.–31. Oktober)

Der Material Player schaut nur einen Zug weit. Darum habe ich **Minimax** gebaut: «Wenn ich das spiele, was ist dann die beste Antwort des Gegners?», und das mehrere Züge tief.

Problem: Je tiefer, desto mehr Stellungen, und zwar exponentiell. Die Lösung ist **Alpha-Beta**. Die Suche merkt sich die beste Untergrenze und Obergrenze und schneidet Züge ab, die sowieso nicht besser sein können.

Gelernt habe ich dabei auch: Wenn ein Bot bei gleich guten Zügen immer den ersten nimmt, spielt er 1000-mal dieselbe Partie. Darum wählt jeder Bot bei Gleichstand zufällig.

### 3. Schneller werden: AlphaBeta V1 bis V6 (4. November)

In mehreren Versionen habe ich die Suche verbessert, vor allem durch **Zugsortierung**: Wenn die guten Züge (zum Beispiel Schlagzüge) zuerst angeschaut werden, kann Alpha-Beta viel mehr abschneiden.

| Gegen den Zufallsspieler, Tiefe 4, 50 Partien | Untersuchte Stellungen | Zeit |
|---|---|---|
| AlphaBeta V1 | ~84 Millionen | ~90 s |
| AlphaBeta V6 | ~31 Millionen | ~13 s |

Bei gleicher Stärke ist das **etwa 7-mal schneller**.

### 4. Ruhesuche: Nicht mitten im Schlagabtausch aufhören (4. November)

Eine Suche mit fester Tiefe hat ein Problem: Sie hört vielleicht genau dann auf, wenn sie gerade eine Figur geschlagen hat, und sieht nicht, dass der Gegner sofort zurückschlägt. Das heisst **Horizont-Effekt**.

Mein `ExtendAslongTakingV1Player` sucht am Ende darum weiter, **solange noch Figuren geschlagen werden können** («extend as long as taking»). Das heisst Ruhesuche oder Quiescence Search.

| 50 Partien | Ergebnis |
|---|---|
| ExtendAslongTaking (Tiefe 4) gegen AlphaBetaV6 (Tiefe 4) | **44 Siege**, 5 Niederlagen, 1 Remis |
| ExtendAslongTaking (Tiefe 3) gegen AlphaBetaV6 (Tiefe 4) | 30 Siege, 10 Niederlagen, 10 Remis |

Sogar mit **einem Zug weniger Tiefe** gewinnt die Ruhesuche klar.

### 5. Denken nach Zeit und Turniere (4.–5. November)

- **`TimeV1Player`:** Er sucht zuerst Tiefe 1, dann 2, dann 3 … bis seine Zeit (zum Beispiel 1 Sekunde pro Zug) abgelaufen ist. Das heisst **Iterative Deepening**.
- **Automatisches Speichern:** Jeder Test wird mit Uhrzeit, Computer, Spielern, Ergebnis und Dauer in `AutoTestergebnisse.csv` geschrieben.
- **Turnier:** Jeder Spieler spielt gegen jeden. Mit 1 Sekunde pro Zug gewann `TimeV1` gegen fast alle anderen Spieler deutlich.

### 6. Der Schritt zur KI: Ein Schachbrett als Zahlen (5.–6. November)

Ein neuronales Netz versteht keine Schachbretter, nur Zahlen. Darum wandelt `BoardAsNumber` jede Stellung in **773 Zahlen** (0 oder 1) um:
- 12 Figurenarten × 64 Felder = 768 Zahlen («Steht auf diesem Feld diese Figur?»)
- 1 Zahl: Wer ist am Zug?
- 4 Zahlen: Rochaderechte

Dazu habe ich meine Klasse `NeuralNetwork` geschrieben:
- beliebig viele Schichten mit beliebig vielen Neuronen
- Gewichte und Biases, Vorwärtsrechnen mit der Sigmoid-Funktion
- zufällige Startwerte

Bevor ich weiterprogrammiert habe, habe ich meine Ideen in einer Prinzipien-Datei aufgeschrieben (`Models/Prinzipien`): Wie sollen Modelle gespeichert werden? Wie soll ein fairer Score berechnet werden?

### 7. Speichern, Laden und das erste Training (9.–11. November)

- **Eigenes Dateiformat:** Ein Netz wird binär gespeichert (Score, Generation, Schichten, alle Biases und Gewichte) und kann wieder geladen werden. Später kam noch ein Text-Tag dazu, der zeigt, wie das Netz entstanden ist. Ältere Dateien ohne Tag lassen sich trotzdem noch laden.
- **`EvolutionTrainer`, Training mit Evolution:** Viele Netze spielen gegen einen Gegner. Die besten überleben, die anderen werden gelöscht. Die Überlebenden werden kopiert und leicht zufällig verändert (mutiert), und dann beginnt die nächste Generation.
- **Score:** Sieg = 1, Remis = ½, Niederlage = 0, gewichtet mit der Stärke des Gegners.
- **Lizenz** hinzugefügt (CC BY-NC-SA 4.0).

### 8. Schneller trainieren (12.–14. November)

Das Training war am Anfang sehr langsam. Zwei grosse Verbesserungen:
- **Netz ~16-mal schneller:** Die meisten der 773 Eingänge sind 0. Ich überspringe sie einfach, weil 0 × Gewicht immer 0 ist.
- **Brett-Umwandlung ~16-mal schneller:** Statt mit Text arbeitet `BoardAsNumber` jetzt direkt mit den Bits der Bitboards.

Dazu kamen: ein korrigierter Score, eine bessere Mutation (jedes Gewicht wird nur mit einer bestimmten Wahrscheinlichkeit verändert) und der Wechsel auf ein Netz mit **773 → 32 → 32 → 1**.

### 9. Mehr Ordnung in der Evolution und ein eigener Trainings-Server (25.–29. November)

- **Neues Schema «20/20/20/20/20»:** Von 100 Netzen pro Generation sind
  - 20 die besten der letzten Generation (unverändert)
  - 20 schwach mutiert (Wahrscheinlichkeit 1 %)
  - 20 mittel mutiert (5 %)
  - 20 stark mutiert (10 %)
  - 20 **Kreuzungen** aus zwei Eltern (jedes Gewicht zufällig von Vater oder Mutter)
- **Tags:** Jedes Netz weiss, wie es entstanden ist. So konnte ich später auswerten, welche Methode am meisten bringt.
- **Training auf meinem Homelab:** Ein Mini-PC (Debian, Docker) trainiert Tag und Nacht. Der Code kommt von GitHub, die Modelle liegen auf dem Server und werden zurück auf den Laptop und auf GitHub kopiert.

### 10. Auswerten, Erkenntnisse und das Netz in der Suche (30. November)

- **`Analyzer`:** Er liest alle gespeicherten Netze und schreibt Score, Generation und Herkunft in eine CSV-Datei. Daraus habe ich Diagramme gemacht.
- **Erkenntnis 1:** Das Netz hat bis etwa Generation 4700 gelernt, danach kam ein **Plateau**. Alle vier Herkünfte (1 %, 5 %, 10 %, Kreuzung) brachten etwa gleich oft das beste Netz hervor.
- **Netz in die Suche einbauen** (`NNExtendAslongTakingV1Player`): Dabei habe ich zwei wichtige Fehler gefunden und behoben.
  - Das Netz bewertet immer aus Sicht von Weiss, die Suche (Negamax) braucht aber die Sicht dessen, **der am Zug ist**. Darum muss die Zahl umgedreht werden, wenn Schwarz zieht.
  - Die Werte des Netzes (0 bis 1) müssen in dieselbe «Währung» wie die übrige Suche umgerechnet werden: 0 = ausgeglichen, plus = gut, minus = schlecht.
- **Erkenntnis 2:** Ein Test zeigte, dass mein Netz **Material kaum versteht**. Ob Weiss oder Schwarz eine Dame mehr hat, war ihm fast egal. Der Grund: Bei der Evolution bekommt ein Netz nur **eine einzige Note nach 40 Partien**. Daraus kann es kaum lernen, welche Teile einer Stellung gut oder schlecht sind.
- **Versuch:** Training direkt mit Suche (Netz + Ruhesuche gegen die Material-Suche).

### 11. Sauber abschliessen und aufräumen (1. Dezember)

Bevor ich zum nächsten Trainingsweg wechsle, habe ich die Evolution sauber fertig gemacht:
- **Fester Zufall (Seed):** Pro Generation spielen alle 100 Netze gegen genau gleich würfelnde Gegner. Das ist fairer und hat weniger Glück im Spiel.
- **Gedächtnis:** Ein Netz, das überlebt, wird mit dem Durchschnitt aus altem und neuem Score bewertet. So fliegt ein gutes Netz nicht wegen einer einzigen Pechrunde raus.
- **Aufräumen:** neue Package-Struktur, alte Spieler ins Archiv, ungenutzter Code entfernt.

**Insgesamt hat die Evolution grob 50–100 Stunden Rechenzeit über mehr als 5500 Generationen trainiert.**

### 12. Der neue Weg: Überwachtes Lernen verstehen (1.–3. Dezember)

Statt einer Note pro 40 Partien soll das Netz für **jede einzelne Stellung** eine richtige Antwort bekommen. Dafür musste ich zuerst die Theorie verstehen:
- **Cost:** Wie falsch liegt das Netz? `(Antwort − richtige Antwort)²`, gemittelt über viele Beispiele.
- **Gradient Descent:** Für jedes Gewicht herausfinden, ob der Fehler grösser oder kleiner wird, wenn man es ein bisschen ändert, und dann einen kleinen Schritt in die Richtung machen, in der der Fehler sinkt.
- **Backpropagation:** Statt jedes Gewicht einzeln auszuprobieren, rechnet man **einmal rückwärts** durchs Netz. Jedes Neuron gibt einen «Wunsch» an die Schicht davor weiter. Ein Gewicht bekommt dabei so viel ab, wie stark sein Eingang aktiv ist.
- **Sigmoid** ist dabei nur ein weiteres «Zahnrad» in der Kette, mit der Übersetzung `B × (1 − B)`.

Ich kannte dafür nur lineare Funktionen. Darum habe ich zuerst mit der **Steigung** gearbeitet (Gewicht um 0.001 ändern, Cost neu messen) und daraus die Regeln selbst hergeleitet.

### 13. Backpropagation selbst programmieren (4.–9. Dezember)

- **`getGradiant` in `NeuralNetwork`:** einmal vorwärts rechnen und jede Schicht speichern, dann von hinten nach vorne die Wünsche an alle Neuronen, Biases und Gewichte ausrechnen.
- **Zuerst die langsame Version:** Die Gewichte habe ich anfangs wirklich angestupst und den Unterschied gemessen. Das war richtig, aber sehr langsam (~21 ms pro Beispiel).
- **Überprüft:** Für jedes Gewicht habe ich Backpropagation mit dem Messen verglichen. Erst stimmten nur die hintersten Gewichte. Nach dem Korrigieren eines Fehlers (beim Weitergeben der Wünsche nach vorne) stimmten **alle** überein.
- **Dann die schnelle Version:** «Wert vorne × Wunsch hinten» statt Messen. Gleiche Zahlen, aber **etwa 2 700-mal schneller** (~0.008 ms pro Beispiel).
- **Gelernt:** In Java zeigen Variablen auf Objekte, sie kopieren sie nicht. `= weights` oder `List.copyOf` hätten meine echten Gewichte überschrieben. Nur `new` macht wirklich ein neues Array.

### 14. Eigene Trainingsdaten und das erste Training (9.–11. Dezember)

- **`TrainingsdatenGenerator`** (in `NnTrainer`): Meine Material-Suche spielt Partien gegen sich selbst, mit 8 zufälligen Zügen am Anfang für Abwechslung. Jede Stellung wird als **FEN** gespeichert, zusammen mit der Bewertung der Suche (umgerechnet auf 0 bis 1, aus Sicht von Weiss).
- **`bewerteStellung`** in den Such-Spielern: wie `chooseMove`, aber sie gibt die **Bewertung** zurück statt den Zug.
- **Alle Prozessorkerne:** Die Partien laufen mit `parallelStream` gleichzeitig. Die gemeinsame Liste ist mit `Collections.synchronizedList` geschützt.
- **Training:** immer 100 zufällige Beispiele, deren Gradienten mitteln, einen Schritt machen. Nach einer Nacht auf dem Mini-PC und einem Vormittag auf dem Laptop:

| Was das Netz denkt (1 = Weiss gewinnt, 0 = Schwarz gewinnt) | Altes Evolutions-Netz | Neues Netz |
|---|---|---|
| Weiss hat eine Dame mehr | 0.82 | **0.96** |
| Schwarz hat eine Dame mehr | 0.82 ❌ | **0.07** ✅ |
| Weiss hat 2 Türme mehr | 0.93 | **0.99** |
| Schwarz hat 2 Türme mehr | 0.86 ❌ | **0.01** ✅ |

| 50 Partien gegen die Material-Suche | Netz | Material | Remis |
|---|---|---|---|
| Altes Evolutions-Netz, Tiefe 2 | 2 | 48 | 0 |
| Neues Netz nach einer Nacht, Tiefe 2 | 0 | 50 | 0 |
| Neues Netz am nächsten Mittag, Tiefe 2 | **21** | 20 | 9 |
| Neues Netz am nächsten Mittag, Tiefe 3 | **24** | 17 | 9 |

Von **0:50 auf Gleichstand** an einem einzigen Vormittag, nachdem das Training schnell genug war.

### 15. «Schüler wird Lehrer»: das Netz trainiert sich selbst (11.–12. Dezember)

Ein Netz, das nur die Material-Suche nachahmt, kann nicht viel besser werden als sie. Darum:
- **Partie-Ergebnis einmischen:** Die richtige Antwort ist jetzt `0.7 × Bewertung der Suche + 0.3 × Ergebnis der Partie`. So lernt das Netz auch, welche Stellungen **wirklich** zu Siegen führen.
- **Automatischer Lehrer-Wechsel:** Nach jeder Trainingsrunde spielt das Netz 100 Partien gegen den aktuellen Lehrer. Gewinnt es klar, wird **es selbst** der neue Lehrer und erzeugt ab dann die Trainingsdaten. So wird der Lehrer mit jeder Runde besser.
- **Die erste lange Trainings-Session** (48 Stunden) läuft auf dem Mini-PC, mit 4 von 6 Kernen.

**Nebenbei:** Ein Kollege hat gegen meinen Bot (mit fast keiner Bedenkzeit) gewonnen. Die Revanche ist schon abgemacht. 😉

---

## 💡 Was ich bisher gelernt habe

- **Suchalgorithmen:** Minimax, Alpha-Beta, Zugsortierung, Ruhesuche, Iterative Deepening
- **Neuronale Netze von innen:** Schichten, Gewichte, Biases, Sigmoid, Vorwärtsrechnen mit Matrizen
- **Evolutionäre Algorithmen:** Selektion, Mutation, Kreuzung, und warum sie bei grossen Netzen an ihre Grenzen kommen
- **Überwachtes Lernen:** Cost, Gradient Descent, Backpropagation, Lernrate, Batches, und wie man seine eigene Backpropagation mit Messen überprüft
- **Trainingsdaten:** selbst erzeugen, Abwechslung durch Zufallszüge, Lehrer-Qualität, Partie-Ergebnisse einmischen
- **Optimierung:** Messen statt raten; dünn besetzte Eingaben überspringen; Bit-Operationen
- **Dateien:** eigene Binärformate mit `DataOutputStream` und `DataInputStream`, rückwärtskompatibel
- **Parallelisierung:** `parallelStream` und Lambdas, `synchronizedList`, und warum Threads keinen gemeinsamen Zufallsgenerator teilen sollten
- **Java-Referenzen:** Eine Variable zeigt auf ein Objekt, sie ist keine Kopie. Nur `new` macht ein neues Objekt.
- **Testen und Auswerten:** automatische Testprotokolle, CSV-Analysen, Diagramme
- **Infrastruktur:** Git und GitHub (Branches, Merge), SSH, Linux-Grundlagen, Docker auf dem eigenen Homelab
- **Die wichtigste Erkenntnis:** Ein Netz kann nur lernen, was ihm die Rückmeldung verrät. Eine Note pro 40 Partien ist sehr wenig, eine Antwort pro Stellung ist sehr viel. Mit Evolution brauchte ich 50–100 Stunden für ein Netz, das kein Material kannte. Mit Backpropagation reichte ein Vormittag für ein Netz, das mit der Material-Suche mithält.

---

## 🚀 Wie geht es weiter?

### Als Nächstes
1. **Der Kreis «Schüler wird Lehrer» läuft:** Ich schaue, wie viele Lehrer-Wechsel das Netz in 48 Stunden schafft und wie stark es danach ist.
2. **Der Zeit-Spieler (`NnTimeV1Player`) wird schneller:** die volle Bedenkzeit richtig nutzen (mit einem Not-Stopp, damit er nie zu spät ist), die beste Zugreihenfolge der letzten Tiefe wiederverwenden, doppelte Rechnungen entfernen.
3. **Trainingsdaten aufbewahren** statt nach jeder Runde wegzuwerfen.

Alles bleibt dabei von mir: **keine fremden Daten, keine Stockfish-Bewertungen** als Lehrer.

### Danach
- **UCI-Protokoll:** Damit meine Engine in normalen Schachprogrammen und vielleicht als Bot auf Lichess spielen kann.
- **Elo messen:** gegen Stockfish mit begrenzter Stärke.
- **Bessere Suche:** zum Beispiel Transpositionstabelle und bessere Zugsortierung.

### Langfristig
- Ein **eigenes kleines Sprachmodell (LLM)** von Grund auf bauen, als nächstes grosses Lernprojekt.
- Ich möchte später einmal bei einer KI-Firma arbeiten, und dieses Projekt ist mein Weg, KI wirklich von innen zu verstehen.

---

## ▶️ Selbst ausprobieren

1. Repository klonen und in IntelliJ als Maven-Projekt öffnen (Java 25)
2. `Main.java`: zwei Spieler auswählen und gegeneinander spielen lassen
3. `Tournier.java`: Turnier mit mehreren Spielern
4. `nn/NnTrainer.java`: überwachtes Lernen starten (Daten erzeugen, trainieren, automatisch den Lehrer wechseln)
5. `nn/EvolutionTrainer.java`: das alte Evolutions-Training
6. `tools/Analyzer.java`: alle gespeicherten Evolutions-Netze als CSV auswerten

---

## 📄 Lizenz

[CC BY-NC-SA 4.0](LICENSE.md): Namensnennung, nicht kommerziell, Weitergabe unter gleichen Bedingungen.

---

<sub>📝 **Hinweis zu diesem README:** Diesen Text habe ich mit Hilfe von KI (Claude) geschrieben, auf Basis meiner Commits, Testergebnisse und Notizen. **Den Code dieses Projekts habe ich selbst geschrieben, Zeile für Zeile.** KI habe ich dabei wie einen Lehrer benutzt: Sie hat mir Konzepte erklärt, Fragen beantwortet und geholfen, Fehler in meinem Code zu finden. Programmiert habe ich selbst, weil ich verstehen will, wie alles funktioniert.</sub>