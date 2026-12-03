package dominion.controller

import dominion.model.Game

/** Starts a game without coupling menu code to a concrete view or session. */
trait GameLauncher:
  def launch(game: Game): Unit

object GameLauncher:
  val noop: GameLauncher = new GameLauncher {
    override def launch(game: Game): Unit = ()
  }
