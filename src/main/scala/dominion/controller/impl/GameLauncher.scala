package dominion.controller.impl

import dominion.controller.*
import dominion.model.GameModel

/** Starts a game without coupling menu code to a concrete view or session. */
trait GameLauncher:
  def launch(game: GameModel): Unit

object GameLauncher:
  val noop: GameLauncher = new GameLauncher {
    override def launch(game: GameModel): Unit = ()
  }
