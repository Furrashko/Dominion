package dominion.util

import java.util.concurrent.atomic.{AtomicInteger, AtomicReference}

/** Collects observer events without mutable test variables. */
final class CollectingObserver[T] extends Observer[T] {
  private val buffer = new AtomicReference(Vector.empty[T])

  def events: Vector[T] = buffer.get()

  def clear(): Unit = buffer.set(Vector.empty)

  override def update(value: T): Unit =
    buffer.updateAndGet(events => events :+ value)
}

/** Counts notifications without mutable test variables. */
final class CountingObserver[T] extends Observer[T] {
  private val counter = new AtomicInteger(0)

  def count: Int = counter.get()

  override def update(value: T): Unit = {
    counter.incrementAndGet()
    ()
  }
}
