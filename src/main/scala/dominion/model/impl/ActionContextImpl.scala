package dominion.model.impl

import dominion.model.*

final class ActionContextImpl(
  val game: GameModel,
  val player: Player,
  val table: SupplyAccess,
  val decisions: DecisionProvider
) extends ActionContext:
  def discardFromHand(target: Player, selected: List[Card]): Unit =
    val remainingCards = scala.collection.mutable.ArrayBuffer.from(target.handCards)
    selected.foreach { card =>
      val index = remainingCards.indexWhere(_ eq card)
      require(index >= 0, "Every selected card must be in the player's hand")
      remainingCards.remove(index)
    }
    selected.foreach { card =>
      require(target.removeCardFromHand(card), "Selected card is no longer in hand")
      target.discardCard(card)
    }

  def trashFromHand(target: Player, card: Card): Unit =
    require(target.removeCardFromHand(card), "Card is no longer in hand")

  def gainToDiscard(card: Card): Option[Card] =
    table.gainCard(card.name).map { gained => player.discardCard(gained); gained }

  def gainToHand(card: Card): Option[Card] =
    table.gainCard(card.name).map { gained => player.addCardToHand(gained); gained }
