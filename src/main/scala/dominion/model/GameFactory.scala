package dominion.model

import dominion.model.playset.PlaySetDefinition
import dominion.util.PlaySet

/** Public game creation API; implementation is delegated to model.impl. */
object GameFactory:
  def availablePlaySets: Vector[PlaySet] = playset.PlaySetCatalog.availablePlaySets
  def create(playerCount: Int, gameMode: GameMode, playSet: Option[PlaySet]): GameModel =
    impl.GameFactoryImpl.create(playerCount, gameMode, playSet)
  def createWithDefinition(
    playerCount: Int,
    gameMode: GameMode,
    playSet: Option[PlaySet],
    definition: PlaySetDefinition
  ): GameModel =
    impl.GameFactoryImpl.createWithDefinition(playerCount, gameMode, playSet, definition)
