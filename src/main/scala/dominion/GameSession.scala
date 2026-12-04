package dominion

import dominion.controller.{GameController, GameLauncher}
import dominion.model.Game
import dominion.util.GameGui
import dominion.view.{GameView, TuiGameInput}

/** Owns a game session and wires its TUI and GUI views to the controller. */
final class GameSession(gui: GameGui) extends GameLauncher:

  override def launch(game: Game): Unit = {
    println("Game successfully initialized.")
    println(s"Players: ${game.players.size}")
    println(s"Game Mode: ${game.gameMode}")
    println(s"PlaySet: ${game.playSet.map(_.displayName).getOrElse("Custom")}")

    val controller = new GameController(game)
    val view = new GameView(controller)
    gui.open(controller, view)

    try new TuiGameInput(controller).run()
    finally {
      gui.close()
      view.detach()
      controller.close()
    }
  }
