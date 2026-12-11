package dominion.controller

import dominion.controller.impl.InitGameEvent
import dominion.model.{GameMode, GameModel}
import dominion.util.{Observable, PlaySet}

/** Public API of the game-initialization controller component. */
trait InitGameControllerApi extends Observable[InitGameEvent]:

  def requestPlayerCount(): Unit
  def submitPlayerCount(input: String): Option[Int]
  def submitPlaySet(input: String, playerCount: Int): Option[GameModel]
  def createGame(
    playerCount: Int,
    gameMode: GameMode,
    playSet: Option[PlaySet]
  ): GameModel
