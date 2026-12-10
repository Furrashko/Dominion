# Task 9 – GUI + event-based TUI (Skizze)

Ziel: **TUI und GUI hängen beide am gleichen Controller**.  
Der Controller besitzt keine `readLine()`-Schleife mehr. Input kommt von außen, Output läuft über Observer-Events.

> **Stand:** Input-Schleifen liegen in `TuiMainMenuInput`, `TuiInitGameInput` und
> `TuiGameInput`. Views registrieren sich selbst. `GameGuiView`/`ScalaFxGameGui`
> laufen parallel zur TUI. `TurnPhase` ist als State-Pattern umgesetzt.
> `GuiAwareDecisionProvider` nutzt für GUI-Kommandos `DecisionProvider.default`
> und für die TUI weiterhin `GameView`.

---

## 1. Ist-Zustand (was bereits gut ist)

- `Observable[T]` / `Observer[T]` existieren bereits.
- `MainMenuController`, `InitGameController`, `GameController` emittieren bereits Events.
- `MainMenuView`, `InitGameView`, `GameView` sind bereits Observer.

## 2. Was noch nicht event-based ist

- `GameController.run()` liest selbst `readLine()`.
- `MainMenuController.run()` liest selbst `readLine()`.
- `InitGameController.run()` liest selbst `readLine()`.
- `CheatModeStrategy`, `HelpStrategy`, `ExitStrategy` machen direkt `println`.
- `GameView` liest bei Kartenentscheidungen direkt `readLine()` (`DecisionProvider`).

Diese Stellen müssen aus dem Controller / den Strategien heraus in Input-Seiten wandern.

---

## 3. Ziel-Architektur

```text
                ┌──────────────────────┐
                │   Controller         │
                │  - Commands          │
                │  - Events            │
                └──────────┬───────────┘
                           │ notifyObservers
          ┌────────────────┼────────────────┐
          ▼                ▼                ▼
   ┌─────────────┐  ┌─────────────┐  ┌─────────────┐
   │ TuiGameView │  │ GameGuiView │  │ ggf. weitere│
   │ Observer    │  │ Observer    │  │ Observer    │
   └──────▲──────┘  └──────▲──────┘  └─────────────┘
          │                │
          │ submit(cmd)    │ Button -> submit(cmd)
   ┌──────┴──────┐         │
   │ TuiInput    │─────────┘
   │ readLine()  │
   └─────────────┘
```

### Controller (skizzenhaft)

```scala
final class GameController(...) extends Observable[GameControllerEvent]:

  def submit(command: String): Boolean = execute(command)

  // execute() bleibt im Kern wie heute:
  // "play 1", "buy Silver", "phase", "undo", "quit", ...
```

Wichtig: `execute()` darf weiterhin `Try`/`Success`/`Failure` nutzen und bei Fehlern
`ShowMessage`-Events emittieren. Das ist schon sauber.

### TUI-Input (neu)

```scala
final class TuiInput(controller: GameController) extends Thread:
  override def run(): Unit =
    var running = true
    while running do
      Option(readLine()) match
        case Some(line) => running = controller.submit(line)
        case None       => running = false
```

### TUI-View (neu / umbenannt)

```scala
final class TuiGameView(controller: GameController)
    extends Observer[GameControllerEvent]:

  controller.addObserver(this)

  override def update(event: GameControllerEvent): Unit =
    println(render(event))
```

### GUI-View (neu)

```scala
final class GameGuiView(controller: GameController)
    extends Observer[GameControllerEvent]:

  controller.addObserver(this)

  override def update(event: GameControllerEvent): Unit =
    Platform.runLater(() => render(event)) // UI nur auf FX-Thread ändern!

  // Buttons rufen controller.submit("play 1"), controller.buy("Silver"), ...
```

---

## 4. Das gleiche Muster für die anderen Controller

- `MainMenuController.submitMenuInput(input: String)`
- `InitGameController.submitPlayerCount(input: String)`
- `InitGameController.submitPlaySet(input: String)`

Die `run()`-Methoden mit `readLine()` wandern in je eine TUI-Input-Klasse.

Die Menu-Strategien sollen nicht mehr `println` machen, sondern Nachrichten
als Events liefern (z. B. `MenuStrategy.execute(): MenuResult` mit
`Continue / Exit / ShowMessage(text) / StartGame(game)`).

---

## 5. DecisionProvider – der einzige wirklich harte Teil

Aktuell blockiert `GameView` synchron in `readLine()`, wenn eine Karte eine
Entscheidung braucht (Cellar, Mine, Militia, ...).

MVP für diese Woche:

- GUI benutzt `DecisionProvider.default` (automatische Auswahl)
- TUI bleibt voll interaktiv
- im Code kurz dokumentieren, dass GUI-Entscheidungen auto gewählt werden

Später / sauber:

- Controller emittiert `RequestDecision(id, candidates, count)`
- TUI/GUI antworten mit `controller.submitDecision(id, indices)`
- `Game.playAction` wird asynchron fortgesetzt

---

## 6. Coverage

- JavaFX-Stage-/Scene-Wiring: `// $COVERAGE-OFF$`
- Reine Zustands→ViewModel-Funktion testen:

```scala
object GameViewModel:
  def apply(game: Game): GameViewModel = ...
```

- Controller- und Observer-Logik bleibt normal testbar.

---

## 7. Reihenfolge (kleine Schritte)

1. ScalaFX-Dependency + `fork := true` ✅ erledigt
2. `GuiSmoke.scala` als Fenster-Smoke-Test ✅ erledigt
3. Input-Schleifen aus den Controllern in TUI-Input-Klassen rausziehen ✅ erledigt
4. Strategien von `println` auf Events umstellen ✅ erledigt
5. Views registrieren sich selbst im Controller ✅ erledigt
6. `GameGuiView` als Observer + Buttons ✅ erledigt
7. TUI-Input + JavaFX parallel starten ✅ erledigt
8. `DecisionProvider.default` für GUI als MVP ✅ erledigt
9. Tests + Coverage ✅ erledigt

Keine bestehende Datei wurde für diese Skizze verändert.
