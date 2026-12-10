package dominion.util

import dominion.controller.GameCommandControllerApi
import dominion.model.DecisionProvider

/** Graphical window abstraction so a game session can run without JavaFX in tests. */
trait GameGui:
  def open(controller: GameCommandControllerApi, interactiveDecisions: DecisionProvider): Unit
  def close(): Unit
