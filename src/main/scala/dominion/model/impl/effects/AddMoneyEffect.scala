package dominion.model.impl.effects

import dominion.model.{CardEffect, Player}

final case class AddMoneyEffect(amount: Int) extends CardEffect {
  require(amount >= 0, "Money amount cannot be negative")

  override def execute(player: Player): Unit =
    player.addMoney(amount)
}
