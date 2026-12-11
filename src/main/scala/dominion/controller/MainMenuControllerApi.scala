package dominion.controller

import dominion.controller.impl.MainMenuEvent
import dominion.util.Observable

/** Public API of the main-menu controller component. */
trait MainMenuControllerApi extends Observable[MainMenuEvent]:

  def showMenu(): Unit
  def handleInput(input: String): Boolean
  def handleEndOfInput(): Boolean
