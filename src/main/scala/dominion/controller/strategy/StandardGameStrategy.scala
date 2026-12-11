package dominion.controller.strategy

import dominion.controller.impl.{GameLauncher, InitGameUi}

class StandardGameStrategy(
  initGameUi: InitGameUi,
  launcher: GameLauncher
) extends MenuStrategy {

  override def execute(): MenuResult = {
    initGameUi.configure().foreach(launcher.launch)
    MenuResult(continue = true)
  }
}
