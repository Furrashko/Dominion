package dominion.view

// $COVERAGE-OFF$
import dominion.model.*
import scalafx.application.Platform

/**
 * Interactive TUI decisions for console input, automatic decisions for GUI
 * commands. Asynchronous decision dialogs are a later Task 9 step.
 */
final class GuiAwareDecisionProvider(interactive: DecisionProvider, guiThreadDecisions: DecisionProvider)
    extends DecisionProvider:

  private def delegate: DecisionProvider =
    if (Platform.isFxApplicationThread) guiThreadDecisions
    else interactive

  override def chooseCardsToDiscard(
    player: Player,
    candidates: List[Card],
    count: Int
  ): List[Card] =
    delegate.chooseCardsToDiscard(player, candidates, count)

  override def chooseCellarDiscards(
    player: Player,
    candidates: List[Card]
  ): List[Card] =
    delegate.chooseCellarDiscards(player, candidates)

  override def chooseCardToTrash(
    player: Player,
    candidates: List[Card]
  ): Option[Card] =
    delegate.chooseCardToTrash(player, candidates)

  override def chooseCardToGain(
    player: Player,
    candidates: List[Card],
    maxCost: Int
  ): Option[Card] =
    delegate.chooseCardToGain(player, candidates, maxCost)

  override def shouldRevealMoat(defendingPlayer: Player): Boolean =
    delegate.shouldRevealMoat(defendingPlayer)
// $COVERAGE-ON$
