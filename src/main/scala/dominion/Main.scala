package dominion

import dominion.controller.MainMenuController
import dominion.view.{MainMenuView, TuiMainMenuInput}

// $COVERAGE-OFF$
@main def main(): Unit = {
  println("Dominion")

  val controller = new MainMenuController(new GameSession)
  val _ = new MainMenuView(controller)

  new TuiMainMenuInput(controller).run()

  println("Game Terminated")
}
// $COVERAGE-ON$
