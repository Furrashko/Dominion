package dominion

import dominion.controller.impl.{GameController, GameLauncher}
import dominion.model.{DecisionProvider, GameModel}
import dominion.util.{ConsoleIO, GameGui}
import dominion.view.{GameView, TuiGameInput}

/** Owns the lifecycle and composition of a single game session. */
final class GameSession(gui: GameGui, decisions: DecisionProvider, console: ConsoleIO) extends GameLauncher:

  override def launch(game: GameModel): Unit = {
    val controller = new GameController(game, decisions)
    val view = new GameView(controller, console)

    def cleanup(): Unit =
      try gui.close()
      finally
        try view.detach()
        finally controller.close()

    try {
      gui.open(controller, view)
      new TuiGameInput(controller, console).run()
    } finally {
      cleanup()
    }
  }
