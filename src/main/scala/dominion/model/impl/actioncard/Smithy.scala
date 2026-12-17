package dominion.model.impl.actioncard

import dominion.model.ActionCard
import dominion.model.impl.BaseActionCard
import dominion.model.impl.effects.DrawCardsEffect

final class Smithy
  extends BaseActionCard(
    name = "Smithy",
    cost = 4,
    effects = List(
      DrawCardsEffect(3)
    )
  )