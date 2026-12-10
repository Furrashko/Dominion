package dominion.util

trait Observer[T] {
  def update(value: T): Unit
}

/**
 * Basic observable implementation.
 * Observer registration is encapsulated so callers cannot modify the set directly.
 */
trait Observable[T] {

  private val registeredObservers =
    new java.util.concurrent.CopyOnWriteArraySet[Observer[T]]()

  def addObserver(observer: Observer[T]): Unit =
    registeredObservers.add(observer)

  def removeObserver(observer: Observer[T]): Unit =
    registeredObservers.remove(observer)

  protected def notifyObservers(value: T): Unit =
    registeredObservers.forEach(_.update(value))
}
