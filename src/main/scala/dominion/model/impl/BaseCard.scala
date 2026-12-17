package dominion.model.impl

import dominion.model.Card

abstract class BaseCard(
  final val name: String,
  final val cost: Int
) extends Card:
  require(name.nonEmpty, "Card name cannot be empty")
  require(cost >= 0, "Card cost cannot be negative")
