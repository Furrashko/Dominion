package dominion.model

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
  def supplyPiles: List[SupplyPile]

  def currentPlayer: Player
  def currentPhase: TurnPhase
  def isGameOver: Boolean
  def canUndo: Boolean
  def canRedo: Boolean
  def currentScores: Map[Int, Int]

  def playAction(card: ActionCard, decisions: DecisionProvider = DecisionProvider.default): Unit
  def playTreasure(card: TreasureCard): Unit
  def buyCard(name: String): Unit
  def advancePhase(): Unit
  def nextTurn(): Unit
  def undo(): Boolean
  def redo(): Boolean

sealed trait GameEvent
final case class CurrentPlayerChanged(player: Player) extends GameEvent
final case class TurnPhaseChanged(player: Player, phase: TurnPhase) extends GameEvent
final case class CardPlayed(player: Player, card: Card) extends GameEvent
final case class CardBought(player: Player, card: Card) extends GameEvent
final case class CardDrawn(player: Player, cards: List[Card]) extends GameEvent
final case class ResourcesChanged(player: Player) extends GameEvent
final case class SupplyChanged(card: Card, remaining: Int) extends GameEvent
final case class GameEnded(scores: Map[Int, Int], winnerIds: List[Int]) extends GameEvent
final case class GameUpdated(reason: String) extends GameEvent
case object GameStateRestored extends GameEvent
