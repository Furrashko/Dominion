package dominion.model.impl

import dominion.model.VictoryCard

final class VictoryCardImpl(
  name: String,
  cost: Int,
  final val victoryPoints: Int
) extends BaseCard(name, cost) with VictoryCard:
  require(victoryPoints >= 0, "Victory points cannot be negative")
