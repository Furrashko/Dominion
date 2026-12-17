package dominion.controller.impl

import dominion.controller.strategy.*

/**
 * Composition factory for the menu strategies.
 *
 * The controller receives the completed registry and therefore does not know
 * or construct concrete strategy implementations.
 */
object MenuStrategyFactory:

  def create(
    initGameUi: InitGameUi,
    launcher: GameLauncher
  ): Map[String, MenuStrategy] =
    Map(
      "0" -> new CheatModeStrategy,
      "1" -> new StandardGameStrategy(initGameUi, launcher),
      "help" -> new HelpStrategy,
      "exit" -> new ExitStrategy
    )
