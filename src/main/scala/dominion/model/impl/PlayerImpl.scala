package dominion.model.impl

import dominion.model.*

import java.util.concurrent.atomic.{AtomicInteger, AtomicReference}
import scala.util.Random

private[model] case class PlayerSnapshot(
  deck: List[Card],
  discardPile: List[Card],
  hand: List[Card],
  playedCards: List[Card],
  actions: Int,
  money: Int,
  buys: Int,
  treasureMoneySpent: Int
)

final class PlayerImpl(
  val id: Int,
  initialActions: Int = 1,
  initialMoney: Int = 0,
  initialBuys: Int = 1
) extends Player {

  private val deck = new Deck
  private val discardPile = new DiscardPile

  private val hand = new AtomicReference[List[Card]](Nil)
  private val played = new AtomicReference[List[Card]](Nil)
  private val actions = new AtomicInteger(initialActions)
  private val money = new AtomicInteger(initialMoney)
  private val buys = new AtomicInteger(initialBuys)
  private val treasureMoneySpent = new AtomicInteger(0)

  def handCards: List[Card] = hand.get()
  def playedCards: List[Card] = played.get()
  def handSize: Int = hand.get().size
  def deckSize: Int = deck.size
  def discardPileSize: Int = discardPile.size

  def perRoundActions: Int = actions.get()
  def perRoundMoney: Int = money.get()
  def perRoundBuys: Int = buys.get()

  def availableActions: Int = actions.get()

  def availableMoney: Int =
    money.get() +
      played.get().collect { case card: TreasureCard => card.value }.sum -
      treasureMoneySpent.get()

  def availableBuys: Int = buys.get()

  def victoryPoints: Int =
    (hand.get() ++ played.get() ++ discardPileCards(discardPileSize) ++ deck.cardsSnapshot)
      .collect { case card: VictoryCard => card.victoryPoints }
      .sum

  def drawCard(): Option[Card] = {
    if (deck.isEmpty && !discardPile.isEmpty) {
      val shuffledCards = Random.shuffle(discardPile.removeAll())
      deck.addAllToTop(shuffledCards)
    }
    deck.draw()
  }

  def drawCardsToHand(count: Int): List[Card] = {
    require(count >= 0, "Draw count cannot be negative")
    val drawnCards = List.fill(count)(drawCard()).flatten
    hand.updateAndGet(current => current ++ drawnCards)
    drawnCards
  }

  def addCardToHand(card: Card): Unit =
    hand.updateAndGet(current => current :+ card)

  def removeCardFromHand(card: Card): Boolean = {
    val current = hand.get()
    val index = current.indexWhere(_ eq card)
    if (index < 0) false
    else {
      hand.set(current.patch(index, Nil, 1))
      true
    }
  }

  def playCard(card: Card): Boolean = {
    if (removeCardFromHand(card)) {
      played.updateAndGet(current => current :+ card)
      true
    } else false
  }

  def playTreasure(card: TreasureCard): Boolean =
    playCard(card)

  def discardCard(card: Card): Unit =
    discardPile.add(card)

  def discardHand(): Unit =
    discardPile.addAll(hand.getAndSet(Nil))

  def discardPlayedCards(): Unit =
    discardPile.addAll(played.getAndSet(Nil))

  def discardPileCards(count: Int): List[Card] =
    discardPile.peekTop(count)

  def takeDiscardCard(index: Int): Option[Card] =
    discardPile.takeAt(index)

  def addCardToDeck(card: Card): Unit =
    deck.addToTop(card)

  def addCardsToDeck(cards: List[Card]): Unit =
    deck.addAllToTop(cards)

  def addActions(amount: Int): Unit = {
    require(amount >= 0, "Action amount cannot be negative")
    actions.addAndGet(amount)
  }

  def useAction(): Unit = {
    require(actions.get() > 0, "No actions available")
    actions.decrementAndGet()
  }

  def addMoney(amount: Int): Unit = {
    require(amount >= 0, "Money amount cannot be negative")
    money.addAndGet(amount)
  }

  def spendMoney(amount: Int): Unit = {
    require(amount >= 0, "Money amount cannot be negative")
    require(availableMoney >= amount, "Not enough money")
    val fromBonus = amount.min(money.get())
    money.addAndGet(-fromBonus)
    treasureMoneySpent.addAndGet(amount - fromBonus)
  }

  def addBuys(amount: Int): Unit = {
    require(amount >= 0, "Buy amount cannot be negative")
    buys.addAndGet(amount)
  }

  def useBuy(): Unit = {
    require(buys.get() > 0, "No buys available")
    buys.decrementAndGet()
  }

  def resetTurnResources(): Unit = {
    actions.set(1)
    money.set(0)
    buys.set(1)
    treasureMoneySpent.set(0)
  }

  private[model] def snapshot: PlayerSnapshot =
    PlayerSnapshot(
      deck.cardsSnapshot,
      discardPile.cardsSnapshot,
      hand.get(),
      played.get(),
      actions.get(),
      money.get(),
      buys.get(),
      treasureMoneySpent.get()
    )

  private[model] def restore(state: PlayerSnapshot): Unit = {
    deck.restore(state.deck)
    discardPile.restore(state.discardPile)
    hand.set(state.hand)
    played.set(state.playedCards)
    actions.set(state.actions)
    money.set(state.money)
    buys.set(state.buys)
    treasureMoneySpent.set(state.treasureMoneySpent)
  }
}
