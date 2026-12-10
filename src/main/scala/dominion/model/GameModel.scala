package dominion.model

import dominion.model.table.PlayTable
import dominion.util.{Observable, PlaySet}

/**
 * Public API of the model component.
 *
 * Controllers and views only depend on this interface. The concrete game
 * implementation and its snapshot/undo internals remain encapsulated.
 */
trait GameModel extends Observable[GameEvent]:

  def players: Vector[Player]
  def gameMode: GameMode
  def playSet: Option[PlaySet]
  def playTable: PlayTable

  def currentPlayer: Player
  def currentPhase: TurnPhase
  def isGameOver: Boolean
  def canUndo: Boolean
  def canRedo: Boolean
  def currentScores: Map[Int, Int]

  def playAction(card: ActionCard, decisions: DecisionProvider): Unit
  def playTreasure(card: TreasureCard): Unit
  def buyCard(name: String): Unit
  def advancePhase(): Unit
  def nextTurn(): Unit
  def undo(): Boolean
  def redo(): Boolean
