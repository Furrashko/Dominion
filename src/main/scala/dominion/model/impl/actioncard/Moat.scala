package dominion.model.impl.actioncard

import dominion.model.ActionCard
import dominion.model.impl.BaseActionCard
import dominion.model.impl.effects.DrawCardsEffect

/**
 * Moat's attack-reaction is evaluated by attacking cards (currently Militia).
 */
final class Moat
  extends BaseActionCard(
    name = "Moat",
    cost = 2,
    effects = List(DrawCardsEffect(2))
  )
