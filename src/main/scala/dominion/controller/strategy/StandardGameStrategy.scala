package dominion.controller.strategy

import dominion.controller.InitGameController
import dominion.model.Game
import dominion.view.{InitGameView, TuiInitGameInput}

class StandardGameStrategy(
                            startGame: Game => Unit
                          ) extends MenuStrategy {

  override def execute(): MenuResult = {
    val initController = new InitGameController
    val initView = new InitGameView

    initController.addObserver(initView)
    new TuiInitGameInput(initController).run().foreach(startGame)

    MenuResult(continue = true)
  }
}
