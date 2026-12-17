package dominion.model

trait SupplyAccess:
  def availableCards: List[Card]
  def gainCard(name: String): Option[Card]

trait DecisionProvider {
  def chooseCardsToDiscard(player: Player, candidates: List[Card], count: Int): List[Card] =
    candidates.take(count)
  def chooseCellarDiscards(player: Player, candidates: List[Card]): List[Card] = Nil
  def chooseCardToTrash(player: Player, candidates: List[Card]): Option[Card] = candidates.headOption
  def chooseCardToGain(player: Player, candidates: List[Card], maxCost: Int): Option[Card] =
    candidates.filter(_.cost <= maxCost).sortBy(card => (-card.cost, card.name)).headOption
  def shouldRevealMoat(defendingPlayer: Player): Boolean =
    defendingPlayer.handCards.exists(_.name == "Moat")
}

object DecisionProvider {
  val default: DecisionProvider = new DecisionProvider {}
}

/** Restricted API supplied to action-card implementations. */
trait ActionContext:
  def game: GameModel
  def player: Player
  def table: SupplyAccess
  def decisions: DecisionProvider
  def discardFromHand(target: Player, selected: List[Card]): Unit
  def trashFromHand(target: Player, card: Card): Unit
  def gainToDiscard(card: Card): Option[Card]
  def gainToHand(card: Card): Option[Card]
