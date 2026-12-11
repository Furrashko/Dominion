# Task 10 – Komponenten & Interfaces

Ziel: Die Anwendung ist in Komponenten geschnitten. Jede Komponente wird über
eine Schnittstelle benutzt; konkrete Implementierungen werden nur noch in der
Komposition (Application Root) erzeugt.

> **Stand:** 393 Tests grün, Statement-Coverage 99,73 %, Branch-Coverage 100 %.
> Die verbleibenden nicht abgedeckten Statements sind defensive
> `require`-Fehlerpfade im Model, keine neuen Task-10-Pfade.

---

## 1. Komponenten

| Komponente | Öffentliche Schnittstelle | Konkrete Implementierung |
| --- | --- | --- |
| Model | `dominion.model.GameModel` | `dominion.model.Game` |
| Game-Controller | `dominion.controller.GameControllerApi` | `GameController` |
| Main-Menu-Controller | `dominion.controller.MainMenuControllerApi` | `MainMenuController` |
| Init-Controller | `dominion.controller.InitGameControllerApi` | `InitGameController` |
| View/Input | `Observer[T]`, `GameControllerApi`, `MainMenuControllerApi`, `InitGameControllerApi` | TUI-/ScalaFX-Views |
| GUI-Fenster | `dominion.util.GameGui` | `ScalaFxGameGui` |
| Spielstart | `dominion.controller.impl.GameLauncher` | `GameSession` |
| Init-UI | `dominion.controller.impl.InitGameUi` | `TuiInitGameUi` |
| Entscheidungen | `dominion.model.DecisionProvider` | `GameView`, `GuiAwareDecisionProvider` |

`GameModel` ist die Model-Fassade. Sie enthält nur die öffentliche Spiel-API
(Spieler, Phase, Züge, Kaufen, Undo/Redo, Events). Snapshot-, Event-Buffer- und
Undo-Interna bleiben in `Game` verborgen. `notifyObservers` ist in `Observable`
jetzt `protected`; Views und fremde Komponenten können Events nicht mehr
manuell auslösen.

---

## 2. Zugriffsregeln

- `controller` importiert **nicht** `view` oder `model.Game`.
- `view` importiert nur Controller-**Interfaces** und Events, keine konkreten
  Controller.
- `model` importiert weder Controller noch View.
- Konkrete Controller/Views/Guis werden nur in `Main`, `GameSession` und
  `TuiInitGameUi` erzeugt (Application Root / Komposition).
- `StandardGameStrategy` kennt keine `InitGameView`/`TuiInitGameInput` mehr,
  sondern nur `InitGameUi` und `GameLauncher`.

Damit hängt die Menü-Strategie nicht mehr an der TUI. Eine andere
Initialisierungs-UI (z. B. GUI) kann `InitGameUi` implementieren und wird an
`MainMenuController` übergeben.

---

## 3. Initialisierung entkoppelt

`InitGameEvent.ShowPlaySets` transportiert die verfügbaren PlaySets jetzt als
Event-Payload:

```scala
case ShowPlaySets(playSets: Vector[PlaySet])
```

Der `InitGameController` liest den Katalog und emittiert die Daten. Die
`InitGameView` rendert nur noch den Payload und importiert keinen
`PlaySetCatalog` mehr. Damit ist auch die View→Model-Abhängigkeit an dieser
Stelle gekapselt.

---

## 4. GameSession ohne `try-finally`

Der Professor hatte das `try-finally` in `GameSession` angesprochen. Der
Lebenszyklus ist jetzt mit `Try` formuliert:

```scala
Try(new TuiGameInput(controller).run()).transform(
  result => { cleanup(); Success(result) },
  error  => { cleanup(); Failure(error) }
).get
```

`cleanup()` schließt GUI, detach't die View und schließt den Controller – bei
Erfolg und bei Fehler. `get` reicht einen ursprünglichen Fehler nach dem
Aufräumen weiter. Der Fehlerpfad ist durch einen Test mit einem absichtlich
werfenden `Reader` abgedeckt.

---

## 5. ScalaMock-Grenztests

`ComponentBoundarySpec` benutzt ScalaMock für die Komponentengrenzen:

- `TuiGameInput` gegen ein Mock-`GameControllerApi`
- `TuiMainMenuInput` gegen ein Mock-`MainMenuControllerApi`
- `MainMenuController` gegen Mock-`InitGameUi` und Mock-`GameLauncher`
- `GameSession` gegen ein Mock-`GameGui`
- `InitGameUi.noop`

Die Tests zeigen, dass die Adapter wirklich nur die Interfaces benutzen und
nicht versehentlich konkrete Implementierungen voraussetzen.

---

## 6. Bauen & Testen

```bash
sbt test
sbt clean coverage test coverageReport
```

Auf Java 21 ausgeführt:

```bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@21/21.0.12/libexec/openjdk.jdk/Contents/Home
sbt -batch clean coverage test coverageReport
```
