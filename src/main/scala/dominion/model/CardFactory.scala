package dominion.model

/** Public card creation API; implementation is delegated to model.impl. */
object CardFactory:
  def create(name: String): Option[Card] = impl.CardFactoryImpl.create(name)
  def apply(name: String): Card = impl.CardFactoryImpl(name)
  def availableNames: Vector[String] = impl.CardFactoryImpl.availableNames
  def createAll(names: Iterable[String]): Option[Vector[Card]] =
    impl.CardFactoryImpl.createAll(names)
