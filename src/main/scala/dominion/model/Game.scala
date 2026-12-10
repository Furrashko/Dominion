package dominion.model

import dominion.model.playset.PlaySetCatalog
import dominion.model.table.{PlayTable, PlayTableFactory}
import dominion.util.PlaySet
import java.util.concurrent.atomic.{AtomicBoolean, AtomicInteger, AtomicReference}
import scala.util.{Failure, Success, Try}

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

private case class GameSnapshot(
  currentPlayerIndex: Int,
  phase: TurnPhase,
  players: Vector[PlayerSnapshot],
  table: Map[String, Int],
  ended: Boolean,
  playersWithStartedTurn: Set[Int]
)

class Game private[model] (
  val players: Vector[Player],
  val gameMode: GameMode,
  val playSet: Option[PlaySet],
  private[model] val playTable: PlayTable
) extends GameModel {

  def this(
    players: Vector[Player],
    gameMode: GameMode,
    playSet: Option[PlaySet]
  ) = this(
    players,
    gameMode,
    playSet,
    PlayTableFactory.create(
      players.size,
      PlaySetCatalog.definition(playSet.getOrElse(PlaySet.FirstGame))
    )
  )

  require(players.size >= 2 && players.size <= 8,
    "A game requires between 2 and 8 players.")
  require(players.map(_.id).distinct.size == players.size,
    "Player IDs must be unique.")

  private val currentPlayerIndex = new AtomicInteger(0)
  private val phase = new AtomicReference[TurnPhase](TurnPhase.Action)
  private val ended = new AtomicBoolean(false)
  private val playersWithStartedTurn = new AtomicReference[Set[Int]](Set(0))

  private val past = new AtomicReference[List[GameSnapshot]](Nil)
  private val future = new AtomicReference[List[GameSnapshot]](Nil)
  private val bufferedEvents = new AtomicReference[Option[Vector[GameEvent]]](None)

  def supplyPiles: List[SupplyPile] =
    playTable.allPiles.map(pile => SupplyPile(pile.card, pile.count))

  def currentPlayer: Player = players(currentPlayerIndex.get())
  def currentPhase: TurnPhase = phase.get()
  def isGameOver: Boolean = ended.get()
  def canUndo: Boolean = past.get().nonEmpty
  def canRedo: Boolean = future.get().nonEmpty

  def currentScores: Map[Int, Int] =
    players.map(player => player.id -> player.victoryPoints).toMap

  private def ensureGameRunning(): Unit =
    require(!ended.get(), "The game has already ended")

  private def ensurePhase(expected: TurnPhase): Unit = {
    ensureGameRunning()
    require(phase.get() == expected, s"Action requires phase $expected")
  }

  private def snapshot: GameSnapshot =
    GameSnapshot(
      currentPlayerIndex.get(),
      phase.get(),
      players.map(_.snapshot),
      playTable.snapshot,
      ended.get(),
      playersWithStartedTurn.get()
    )

  private def restore(state: GameSnapshot): Unit = {
    currentPlayerIndex.set(state.currentPlayerIndex)
    phase.set(state.phase)
    ended.set(state.ended)
    playersWithStartedTurn.set(state.playersWithStartedTurn)
    players.zip(state.players).foreach { case (player, playerState) =>
      player.restore(playerState)
    }
    playTable.restore(state.table)
  }

  private def emit(event: GameEvent): Unit =
    bufferedEvents.get() match {
      case Some(events) => bufferedEvents.set(Some(events :+ event))
      case None => notifyObservers(event)
    }

  private def execute[A](reason: String)(operation: => A): A = {
    ensureGameRunning()
    val before = snapshot
    bufferedEvents.set(Some(Vector.empty))

    val result = Try {
      val value = operation
      checkGameEnd()
      value
    } match {
      case Success(value) => value
      case Failure(exception) =>
        restore(before)
        bufferedEvents.set(None)
        throw exception
    }

    val committedEvents =
      bufferedEvents.get().getOrElse(Vector.empty) :+ GameUpdated(reason)
    past.set(before :: past.get())
    future.set(Nil)
    bufferedEvents.set(None)
    committedEvents.foreach(notifyObservers)
    result
  }

  def playAction(
    card: ActionCard,
    decisions: DecisionProvider = DecisionProvider.default
  ): Unit = execute(s"play:${card.name}") {
    ensurePhase(TurnPhase.Action)
    require(currentPlayer.availableActions > 0, "No actions available")
    require(currentPlayer.handCards.exists(_ eq card),
      "Card is not in the player's hand")

    currentPlayer.useAction()
    require(currentPlayer.playCard(card), "Card could not be played")
    card.play(new ActionContext(this, currentPlayer, playTable, decisions))
    emit(CardPlayed(currentPlayer, card))
    emit(ResourcesChanged(currentPlayer))
  }

  def playTreasure(card: TreasureCard): Unit =
    execute(s"treasure:${card.name}") {
      ensurePhase(TurnPhase.Buy)
      require(currentPlayer.handCards.exists(_ eq card),
        "Card is not in the player's hand")
      require(currentPlayer.playTreasure(card), "Treasure could not be played")
      emit(CardPlayed(currentPlayer, card))
      emit(ResourcesChanged(currentPlayer))
    }

  def buyCard(name: String): Unit = execute(s"buy:$name") {
    ensurePhase(TurnPhase.Buy)
    val pile = findPile(name).getOrElse {
      throw new IllegalArgumentException(s"Unknown card pile: $name")
    }
    require(!pile.isEmpty, s"${pile.card.name} pile is empty")
    val card = pile.card
    require(currentPlayer.availableBuys > 0, "No buys available")
    require(currentPlayer.availableMoney >= card.cost, "Not enough money")

    currentPlayer.spendMoney(card.cost)
    currentPlayer.useBuy()
    // The pile was checked above; nothing can empty it before this call.
    val boughtCard = playTable.buyCard(card.name).get
    currentPlayer.discardCard(boughtCard)
    emit(CardBought(currentPlayer, boughtCard))
    emit(SupplyChanged(boughtCard, pile.count))
    emit(ResourcesChanged(currentPlayer))
  }

  private def findPile(name: String) =
    playTable.allPiles.find(_.card.name.equalsIgnoreCase(name.trim))

  private[model] def gainFromSupply(name: String): Option[Card] = {
    val gained = findPile(name).flatMap(pile => playTable.buyCard(pile.card.name))
    gained.foreach { card =>
      emit(SupplyChanged(card, findPile(card.name).map(_.count).getOrElse(0)))
    }
    gained
  }

  def advancePhase(): Unit = execute("advance-phase") {
    phase.get().advance(this)
  }

  private[model] def enterBuyPhase(): Unit = {
    phase.set(TurnPhase.Buy)
    emit(TurnPhaseChanged(currentPlayer, phase.get()))
  }

  private[model] def enterCleanupPhase(): Unit = {
    phase.set(TurnPhase.Cleanup)
    emit(TurnPhaseChanged(currentPlayer, phase.get()))
  }

  private[model] def startNextTurn(): Unit = {
    currentPlayer.discardHand()
    currentPlayer.discardPlayedCards()

    currentPlayerIndex.set((currentPlayerIndex.get() + 1) % players.size)
    phase.set(TurnPhase.Action)
    currentPlayer.resetTurnResources()

    val drawn =
      if (playersWithStartedTurn.get().contains(currentPlayerIndex.get())) {
        currentPlayer.drawCardsToHand(5)
      } else {
        playersWithStartedTurn.updateAndGet(_ + currentPlayerIndex.get())
        Nil
      }

    if (drawn.nonEmpty) emit(CardDrawn(currentPlayer, drawn))
    emit(CurrentPlayerChanged(currentPlayer))
    emit(TurnPhaseChanged(currentPlayer, phase.get()))
    emit(ResourcesChanged(currentPlayer))
  }

  /**
   * Advances directly to the next player's turn as one undoable operation.
   * This is intentionally a compact notification API: observers receive only
   * CurrentPlayerChanged, not the internal phase transitions or GameUpdated.
   */
  def nextTurn(): Unit = {
    ensureGameRunning()
    val before = snapshot

    currentPlayer.discardHand()
    currentPlayer.discardPlayedCards()

    currentPlayerIndex.set((currentPlayerIndex.get() + 1) % players.size)
    phase.set(TurnPhase.Action)
    currentPlayer.resetTurnResources()

    if (playersWithStartedTurn.get().contains(currentPlayerIndex.get())) {
      currentPlayer.drawCardsToHand(5)
    } else {
      playersWithStartedTurn.updateAndGet(_ + currentPlayerIndex.get())
    }

    past.set(before :: past.get())
    future.set(Nil)
    notifyObservers(CurrentPlayerChanged(currentPlayer))
  }

  private def checkGameEnd(): Unit = {
    if (!ended.get() && playTable.isGameOver) {
      ended.set(true)
      val scores = currentScores
      val highestScore = scores.values.max
      val winners = scores.collect {
        case (id, score) if score == highestScore => id
      }.toList
      emit(GameEnded(scores, winners))
    }
  }

  def undo(): Boolean =
    past.get() match {
      case previous :: remaining =>
        future.updateAndGet(current => snapshot :: current)
        past.set(remaining)
        restore(previous)
        notifyObservers(GameStateRestored)
        notifyObservers(GameUpdated("undo"))
        true
      case Nil => false
    }

  def redo(): Boolean =
    future.get() match {
      case next :: remaining =>
        past.updateAndGet(current => snapshot :: current)
        future.set(remaining)
        restore(next)
        notifyObservers(GameStateRestored)
        notifyObservers(GameUpdated("redo"))
        true
      case Nil => false
    }
}
