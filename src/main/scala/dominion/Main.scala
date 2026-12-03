package dominion

import dominion.controller.{GameController, MainMenuController}
import dominion.model.Game
import dominion.view.{GameView, MainMenuView, TuiGameInput, TuiMainMenuInput}

// $COVERAGE-OFF$
@main def main(): Unit = {
  println("Dominion")

  val controller = new MainMenuController(
    startGame = (game: Game) => {
      println("Game successfully initialized.")
      println(s"Players: ${game.players.size}")
      println(s"Game Mode: ${game.gameMode}")
      println(s"PlaySet: ${game.playSet.map(_.displayName).getOrElse("Custom")}")

      val gameView = new GameView
      val gameController = new GameController(
        game = game,
        decisions = gameView
      )

      gameView.attach(gameController)
      try new TuiGameInput(gameController).run()
      finally {
        gameView.detach()
        gameController.close()
      }
    }
  )

  val view = new MainMenuView
  controller.addObserver(view)
  new TuiMainMenuInput(controller).run()

  println("Game Terminated")
}
// $COVERAGE-ON$
