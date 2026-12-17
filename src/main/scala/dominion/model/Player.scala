package dominion.model

/** Public player API. State management is implemented in model.impl.PlayerImpl. */
trait Player:
  def id: Int
  def handCards: List[Card]
  def playedCards: List[Card]
  def handSize: Int
  def deckSize: Int
  def discardPileSize: Int
  def perRoundActions: Int
  def perRoundMoney: Int
  def perRoundBuys: Int
  def availableActions: Int
  def availableMoney: Int
  def availableBuys: Int
  def victoryPoints: Int
  def drawCard(): Option[Card]
  def drawCardsToHand(count: Int): List[Card]
  def addCardToHand(card: Card): Unit
  def removeCardFromHand(card: Card): Boolean
  def playCard(card: Card): Boolean
  def playTreasure(card: TreasureCard): Boolean
  def discardCard(card: Card): Unit
  def discardHand(): Unit
  def discardPlayedCards(): Unit
  def discardPileCards(count: Int): List[Card]
  def takeDiscardCard(index: Int): Option[Card]
  def addCardToDeck(card: Card): Unit
  def addCardsToDeck(cards: List[Card]): Unit
  def addActions(amount: Int): Unit
  def useAction(): Unit
  def addMoney(amount: Int): Unit
  def spendMoney(amount: Int): Unit
  def addBuys(amount: Int): Unit
  def useBuy(): Unit
  def resetTurnResources(): Unit

