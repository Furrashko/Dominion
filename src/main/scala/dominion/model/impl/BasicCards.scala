
package dominion.model.impl

import dominion.model.*

object BasicCards {

  // Victory Cards
  val estate: VictoryCard =
    CardFactoryImpl.createEstate()

  val duchy: VictoryCard =
    CardFactoryImpl.createDuchy()

  val province: VictoryCard =
    CardFactoryImpl.createProvince()

  // Treasure Cards
  val copper: TreasureCard =
    CardFactoryImpl.createCopper()

  val silver: TreasureCard =
    CardFactoryImpl.createSilver()

  val gold: TreasureCard =
    CardFactoryImpl.createGold()
}
