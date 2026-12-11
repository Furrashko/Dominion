package dominion

import dominion.controller.impl.{GameController, GameLauncher}
import dominion.model.GameModel
import dominion.util.GameGui
import dominion.view.{GameView, TuiGameInput}

/** Owns the lifecycle and composition of a single game session. */
final class GameSession(gui: GameGui) extends GameLauncher:

  override def launch(game: GameModel): Unit = {
    val controller = new GameController(game)
    val view = new GameView(controller)

    def cleanup(): Unit =
      try gui.close()
      finally
        try view.detach()
        finally controller.close()

    try {
      gui.open(controller, view)
      new TuiGameInput(controller).run()
    } finally {
      cleanup()
    }
  }
