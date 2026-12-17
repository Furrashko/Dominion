package dominion.model.impl

import dominion.model.TreasureCard

final class TreasureCardImpl(
  name: String,
  cost: Int,
  final val value: Int
) extends BaseCard(name, cost) with TreasureCard:
  require(value >= 0, "Treasure value cannot be negative")
