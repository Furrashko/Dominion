package dominion.model.impl

import dominion.model.*

abstract class BaseActionCard(
  name: String,
  cost: Int,
  final val effects: List[CardEffect] = Nil
) extends BaseCard(name, cost) with ActionCard:
  def play(player: Player): Unit =
    effects.foreach(_.execute(player))
  def play(context: ActionContext): Unit =
    play(context.player)
