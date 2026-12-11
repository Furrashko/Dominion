package dominion.controller.impl

import dominion.controller.*
import dominion.model.{GameMode, GameModel}
import dominion.util.PlaySet

/** Required initialization capabilities provided by the model/application boundary. */
trait GameSetupPort:
  def availablePlaySets: Vector[PlaySet]
  def createGame(
    playerCount: Int,
    gameMode: GameMode,
    playSet: Option[PlaySet]
  ): GameModel

object GameSetupPort:
  /** Default composition for the standalone application. Tests can inject a fake port. */
  val default: GameSetupPort = new GameSetupPort:
    override def availablePlaySets: Vector[PlaySet] =
      dominion.model.playset.PlaySetCatalog.availablePlaySets

    override def createGame(
      playerCount: Int,
      gameMode: GameMode,
      playSet: Option[PlaySet]
    ): GameModel =
      dominion.model.GameFactory.create(playerCount, gameMode, playSet)
