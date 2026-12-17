package dominion.model.impl.actioncard

import dominion.model.ActionCard
import dominion.model.impl.BaseActionCard
import dominion.model.impl.effects.{AddActionsEffect, DrawCardsEffect}

final class Village
  extends BaseActionCard(
    name = "Village",
    cost = 3,
    effects = List(
      DrawCardsEffect(1),
      AddActionsEffect(2)
    )
  )