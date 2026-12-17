package dominion.model.impl

import dominion.model.Card
import java.util.concurrent.atomic.AtomicReference
import scala.util.Random

class Deck(initialCards: List[Card] = Nil) {

  private val cards = new AtomicReference[List[Card]](initialCards)

  def isEmpty: Boolean =
    cards.get().isEmpty

  def size: Int =
    cards.get().size

  def peek: Option[Card] =
    cards.get().headOption

  def draw(): Option[Card] =
    cards.get() match {
      case head :: tail =>
        cards.set(tail)
        Some(head)

      case Nil =>
        None
    }

  def addToTop(card: Card): Unit =
    cards.updateAndGet(current => card :: current)

  def addToBottom(card: Card): Unit =
    cards.updateAndGet(current => current :+ card)

  def addAllToTop(newCards: List[Card]): Unit =
    cards.updateAndGet(current => newCards ::: current)

  def shuffle(): Unit =
    cards.updateAndGet(current => Random.shuffle(current))

  def clear(): Unit =
    cards.set(Nil)

  private[model] def cardsSnapshot: List[Card] =
    cards.get()

  private[model] def restore(
                              snapshot: List[Card]
                            ): Unit =
    cards.set(snapshot)
}
