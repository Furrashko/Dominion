package dominion.model.impl.table

import dominion.model.*
import dominion.model.impl.CardFactoryImpl
import dominion.model.playset.PlaySetDefinition

private[model] object PlayTableFactory {

  def create(
              playerCount: Int,
              definition: PlaySetDefinition
            ): PlayTable = {
    require(playerCount >= 2 && playerCount <= 8,
      "Player count must be between 2 and 8")

    // PlaySetDefinition already validates count and uniqueness of the cards.
    val actionCards = definition.createActionCards

    val victoryCards = if (playerCount <= 2) 8 else 12

    val basicCards = List(
      (CardFactoryImpl.createCopper(), 60 - 7 * playerCount),
      (CardFactoryImpl.createSilver(), 40),
      (CardFactoryImpl.createGold(), 30),
      (CardFactoryImpl.createEstate(), victoryCards),
      (CardFactoryImpl.createDuchy(), victoryCards),
      (CardFactoryImpl.createProvince(), victoryCards)
    )

    val actionPiles = actionCards.toList.map(card => (card: Card, 10))
    new PlayTable(basicCards ++ actionPiles)
  }
}
