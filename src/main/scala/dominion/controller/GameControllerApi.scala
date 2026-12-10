package dominion.controller

import dominion.model.{DecisionProvider, GameModel}
import dominion.util.Observable

/** Public API of the game controller component. */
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

  def execute(command: String): Boolean
  def showInitialState(): Unit
  def showPrompt(): Unit
  def close(): Unit
