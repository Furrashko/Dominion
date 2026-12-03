package dominion.view

import dominion.controller.GameController
import dominion.model.DecisionProvider

/** Graphical window abstraction so a game session can run without JavaFX in tests. */
trait GameGui:
  def open(controller: GameController, interactiveDecisions: DecisionProvider): Unit
  def close(): Unit
