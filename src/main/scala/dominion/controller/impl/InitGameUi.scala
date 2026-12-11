package dominion.controller.impl

import dominion.controller.*
import dominion.model.GameModel

/**
 * UI boundary for interactive game initialization.
 *
 * The menu strategy depends on this interface instead of creating concrete
 * TUI views, which keeps the controller component independent of the view.
 */
trait InitGameUi:
  def configure(): Option[GameModel]

object InitGameUi:
  val noop: InitGameUi = new InitGameUi {
    override def configure(): Option[GameModel] = None
  }
