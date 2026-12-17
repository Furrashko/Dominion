package dominion.model.impl.actioncard

import dominion.model.ActionCard
import dominion.model.impl.BaseActionCard
import dominion.model.impl.effects.{AddBuysEffect, AddMoneyEffect}

final class Woodcutter
  extends BaseActionCard(
    name = "Woodcutter",
    cost = 3,
    effects = List(
      AddMoneyEffect(2),
      AddBuysEffect(1)
    )
  )
