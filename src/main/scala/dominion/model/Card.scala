package dominion.model

/** Read-only public contract for every card. */
trait Card:
  def name: String
  def cost: Int
