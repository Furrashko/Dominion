package dominion.model.impl.actioncard

import dominion.model.ActionCard
import dominion.model.impl.BaseActionCard
import dominion.model.impl.effects.{AddActionsEffect, DrawCardsEffect, AddBuysEffect, AddMoneyEffect}

final class Market
  extends BaseActionCard(
    name = "Market",
    cost = 5,
    effects = List(
      DrawCardsEffect(1),
      AddActionsEffect(1),
      AddBuysEffect(1),
      AddMoneyEffect(1)
    )
  )
