
package dominion.controller.strategy

import dominion.controller.InitGameController
import dominion.model.Game
import dominion.view.InitGameView

class StandardGameStrategy(
                            startGame: Game => Unit
                          ) extends MenuStrategy {

  override def execute(): Boolean = {

    val initController = new InitGameController

    val initView = new InitGameView

    initController.addObserver(initView)

    initController.run().foreach(startGame)

    true
  }
}
