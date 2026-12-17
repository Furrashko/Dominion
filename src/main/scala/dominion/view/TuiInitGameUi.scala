package dominion.view

import dominion.controller.impl.{GameSetupPort, InitGameController, InitGameUi}
import dominion.model.GameModel
import dominion.util.ConsoleIO
import dominion.view.{InitGameView, TuiInitGameInput}

/**
 * Composition adapter for interactive TUI game initialization.
 *
 * This lives in the application root because it wires a concrete controller
 * and concrete views together. The controller itself only sees InitGameUi.
 */
final class TuiInitGameUi(setup: GameSetupPort, console: ConsoleIO) extends InitGameUi:

  override def configure(): Option[GameModel] = {
    val controller = new InitGameController(setup)
    val _ = new InitGameView(controller, console)
    new TuiInitGameInput(controller, console).run()
  }
