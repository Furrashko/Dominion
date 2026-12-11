package dominion

import dominion.controller.impl.MainMenuController
import dominion.view.{MainMenuView, ScalaFxGameGui, TuiInitGameUi, TuiMainMenuInput}

// $COVERAGE-OFF$
@main def main(): Unit = {
  println("Dominion")

  val controller = new MainMenuController(
    new GameSession(new ScalaFxGameGui),
    new TuiInitGameUi
  )
  val _ = new MainMenuView(controller)

  new TuiMainMenuInput(controller).run()

  ScalaFxGameGui.shutdown()
  println("Game Terminated")
}
// $COVERAGE-ON$
