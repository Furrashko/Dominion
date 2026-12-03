package dominion.controller.strategy

import dominion.controller.{GameLauncher, InitGameController}
import dominion.view.{InitGameView, TuiInitGameInput}

class StandardGameStrategy(
                            launcher: GameLauncher
                          ) extends MenuStrategy {

  override def execute(): MenuResult = {
    val initController = new InitGameController
    val _ = new InitGameView(initController)

    new TuiInitGameInput(initController).run().foreach(launcher.launch)

    MenuResult(continue = true)
  }
}
