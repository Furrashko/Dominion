package dominion.controller

import dominion.controller.impl.GameControllerEvent
import dominion.model.{DecisionProvider, GameModel}
import dominion.util.Observable

/** Core game-controller API shared by all presentation clients. */
trait GameControllerApi extends Observable[GameControllerEvent]:

  def game: GameModel
  def setDecisionProvider(provider: DecisionProvider): Unit

  def playHandCard(index: Int): Unit
  def playAction(index: Int): Unit
  def playTreasure(index: Int): Unit
  def buy(cardName: String): Unit
  def advancePhase(): Unit
  def undo(): Boolean
  def redo(): Boolean
  def close(): Unit
