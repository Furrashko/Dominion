package dominion

import dominion.controller.impl.{GameLauncher, GameSetupPort, InitGameUi, MainMenuController, MenuStrategyFactory}
import dominion.model.DecisionProvider
import dominion.util.ConsoleIO
import dominion.view.{MainMenuView, ScalaFxGameGui, TuiInitGameUi, TuiMainMenuInput}

// $COVERAGE-OFF$
@main def main(): Unit = {
  val console = ConsoleIO.system
  console.println("Dominion")

  val gameGui = new ScalaFxGameGui(DecisionProvider.default)
  val gameLauncher: GameLauncher =
    new GameSession(gameGui, DecisionProvider.default, console)
  val initGameUi: InitGameUi =
    new TuiInitGameUi(GameSetupPort.default, console)
  val menuStrategies = MenuStrategyFactory.create(initGameUi, gameLauncher)
  val controller = new MainMenuController(menuStrategies)
  val _ = new MainMenuView(controller, console)

  new TuiMainMenuInput(controller, console).run()

  ScalaFxGameGui.shutdown()
  console.println("Game Terminated")
}
// $COVERAGE-ON$
