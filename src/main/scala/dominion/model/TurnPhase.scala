
package dominion.model

/** State pattern: every phase decides how the game advances from itself. */
sealed trait TurnPhase:

  def next: Option[TurnPhase]

  private[model] def advance(game: Game): Unit

object TurnPhase:

  case object Action extends TurnPhase:
    override def next: Option[TurnPhase] = Some(Buy)

    private[model] def advance(game: Game): Unit =
      game.enterBuyPhase()

  case object Buy extends TurnPhase:
    override def next: Option[TurnPhase] = Some(Cleanup)

    private[model] def advance(game: Game): Unit =
      game.enterCleanupPhase()

  case object Cleanup extends TurnPhase:
    override def next: Option[TurnPhase] = None

    private[model] def advance(game: Game): Unit =
      game.startNextTurn()
