package dominion.model.impl.table

import dominion.model.Card
import java.util.concurrent.atomic.AtomicInteger

private[model] final class CardPile(
                      val card: Card,
                      initialAmount: Int
                    ) {
  require(initialAmount >= 0, "Initial amount cannot be negative")

  private val amount = new AtomicInteger(initialAmount)

  def count: Int = amount.get()

  def isEmpty: Boolean = amount.get() == 0

  def take(): Option[Card] =
    if (isEmpty) None
    else {
      amount.decrementAndGet()
      Some(card)
    }

  private[model] def restore(value: Int): Unit = {
    require(value >= 0, "Pile amount cannot be negative")
    amount.set(value)
  }
}
