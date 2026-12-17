package dominion.model.impl

import dominion.model.Card
import java.util.concurrent.atomic.AtomicReference

class DiscardPile(initialCards: List[Card] = Nil) {

  private val cards = new AtomicReference[List[Card]](initialCards)

  def isEmpty: Boolean =
    cards.get().isEmpty

  def size: Int =
    cards.get().size

  def peek: Option[Card] =
    cards.get().headOption

  def peekTop(count: Int): List[Card] = {
    require(count >= 0, "Count cannot be negative")
    cards.get().take(count)
  }

  def add(card: Card): Unit =
    cards.updateAndGet(current => card :: current)

  def addAll(newCards: List[Card]): Unit =
    cards.updateAndGet(current => newCards ::: current)

  def draw(): Option[Card] =
    cards.get() match {
      case head :: tail =>
        cards.set(tail)
        Some(head)

      case Nil =>
        None
    }

  def takeTop(count: Int): List[Card] = {
    require(count >= 0, "Count cannot be negative")

    val current = cards.get()
    val takenCards = current.take(count)
    cards.set(current.drop(count))

    takenCards
  }

  def takeAt(index: Int): Option[Card] = {
    val current = cards.get()
    if (index < 0 || index >= current.size)
      None
    else {
      val (before, after) = current.splitAt(index)
      val selectedCard = after.head
      cards.set(before ::: after.tail)
      Some(selectedCard)
    }
  }

  def removeAll(): List[Card] =
    cards.getAndSet(Nil)

  private[model] def cardsSnapshot: List[Card] =
    cards.get()

  private[model] def restore(
                              snapshot: List[Card]
                            ): Unit =
    cards.set(snapshot)
}
