package dominion.controller.impl

import dominion.controller.{InitGameControllerApi}
import dominion.model.*
import dominion.util.PlaySet

enum InitGameEvent {
  case ShowPlayerCountPrompt
  case PlayerCountSelected(count: Int)
  case ShowPlaySetSelection
  case ShowPlaySets(playSets: Vector[PlaySet])
  case PlaySetSelected(playSet: PlaySet)
  case InvalidInput(min: Int, max: Int)
  case InvalidPlaySetInput(validIds: Vector[Int])
}

object InitGameController {
  def parseNumberInput(input: String, min: Int, max: Int): Option[Int] =
    input.toIntOption.filter(number => number >= min && number <= max)
}

class InitGameController(
  setup: GameSetupPort = GameSetupPort.default
) extends InitGameControllerApi {

  def requestPlayerCount(): Unit =
    notifyObservers(InitGameEvent.ShowPlayerCountPrompt)

  /** Accepts one player-count line and returns the parsed count when valid. */
  def submitPlayerCount(input: String): Option[Int] =
    InitGameController.parseNumberInput(input, 2, 8) match {
      case some @ Some(count) =>
        notifyObservers(InitGameEvent.PlayerCountSelected(count))
        notifyObservers(InitGameEvent.ShowPlaySetSelection)
        notifyObservers(InitGameEvent.ShowPlaySets(setup.availablePlaySets))
        some

      case None =>
        notifyObservers(InitGameEvent.InvalidInput(2, 8))
        None
    }

  /** Accepts one PlaySet line and creates the game when the selection is valid. */
  def submitPlaySet(input: String, playerCount: Int): Option[GameModel] = {
    val available = setup.availablePlaySets
    val validIds = available.map(_.id)

    input.toIntOption.flatMap(id => available.find(_.id == id)) match {
      case some @ Some(playSet) =>
        notifyObservers(InitGameEvent.PlaySetSelected(playSet))
        some.map(selected =>
          createGame(playerCount, GameMode.StandardDeck, Some(selected)))

      case None =>
        notifyObservers(InitGameEvent.InvalidPlaySetInput(validIds))
        None
    }
  }

  def createGame(
    playerCount: Int,
    gameMode: GameMode,
    playSet: Option[PlaySet]
  ): GameModel =
    setup.createGame(playerCount, gameMode, playSet)
}
