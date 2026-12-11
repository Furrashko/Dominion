package dominion.view

import dominion.controller.impl.{InitGameController, InitGameUi}
import dominion.model.GameModel
import dominion.view.{InitGameView, TuiInitGameInput}

/**
 * Composition adapter for interactive TUI game initialization.
 *
 * This lives in the application root because it wires a concrete controller
 * and concrete views together. The controller itself only sees InitGameUi.
 */
final class TuiInitGameUi extends InitGameUi:

  override def configure(): Option[GameModel] = {
    val controller = new InitGameController
    val _ = new InitGameView(controller)
    new TuiInitGameInput(controller).run()
  }
