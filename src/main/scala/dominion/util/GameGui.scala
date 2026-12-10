package dominion.util

import dominion.controller.GameControllerApi
import dominion.model.DecisionProvider

/** Graphical window abstraction so a game session can run without JavaFX in tests. */
trait GameGui:
  def open(controller: GameControllerApi, interactiveDecisions: DecisionProvider): Unit
  def close(): Unit
