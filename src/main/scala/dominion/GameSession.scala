package dominion

import dominion.controller.{GameController, GameLauncher}
import dominion.model.Game
import dominion.view.{GameView, TuiGameInput}

/** Owns a TUI game session and wires its view to the controller. */
final class GameSession extends GameLauncher:

  override def launch(game: Game): Unit = {
    println("Game successfully initialized.")
    println(s"Players: ${game.players.size}")
    println(s"Game Mode: ${game.gameMode}")
    println(s"PlaySet: ${game.playSet.map(_.displayName).getOrElse("Custom")}")

    val controller = new GameController(game)
    val view = new GameView(controller)
    controller.setDecisionProvider(view)

    try new TuiGameInput(controller).run()
    finally {
      view.detach()
      controller.close()
    }
  }
