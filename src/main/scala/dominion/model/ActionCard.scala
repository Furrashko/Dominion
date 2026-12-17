package dominion.model

/** Public contract for action cards. Concrete behavior lives in model.impl. */
trait ActionCard extends Card:
  def effects: List[CardEffect]
  def play(player: Player): Unit
  def play(context: ActionContext): Unit
