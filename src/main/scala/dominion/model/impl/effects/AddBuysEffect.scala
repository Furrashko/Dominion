package dominion.model.impl.effects

import dominion.model.{CardEffect, Player}

final case class AddBuysEffect(amount: Int) extends CardEffect {
  require(amount >= 0, "Buy amount cannot be negative")

  override def execute(player: Player): Unit =
    player.addBuys(amount)
}
