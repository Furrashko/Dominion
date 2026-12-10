package dominion.controller.strategy

import dominion.controller.{GameLauncher, InitGameUi}

class StandardGameStrategy(
  initGameUi: InitGameUi,
  launcher: GameLauncher
) extends MenuStrategy {

  override def execute(): MenuResult = {
    initGameUi.configure().foreach(launcher.launch)
    MenuResult(continue = true)
  }
}
