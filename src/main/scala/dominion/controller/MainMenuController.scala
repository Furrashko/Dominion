package dominion.controller

import dominion.controller.strategy.*
import dominion.model.Game
import dominion.util.Observable

enum MainMenuEvent {
  case ShowMenu
  case ShowMessage(message: String)
}

class MainMenuController(
                          startGame: Game => Unit
                        ) extends Observable[MainMenuEvent] {

  private val strategies: Map[String, MenuStrategy] = Map(
    "0" -> new CheatModeStrategy,
    "1" -> new StandardGameStrategy(startGame),
    "help" -> new HelpStrategy,
    "exit" -> new ExitStrategy
  )

  def showMenu(): Unit =
    notifyObservers(MainMenuEvent.ShowMenu)

  /** Handles one menu line and returns true while the menu should continue. */
  def handleInput(input: String): Boolean =
    strategies.get(input) match {
      case Some(strategy) =>
        val result = strategy.execute()
        result.message.foreach(message =>
          notifyObservers(MainMenuEvent.ShowMessage(message)))
        result.continue

      case None =>
        val message =
          if (input.isEmpty) "Empty Input"
          else "Invalid/Unknown input"

        notifyObservers(MainMenuEvent.ShowMessage(message))
        true
    }

  /** Handles console EOF and stops the menu. */
  def handleEndOfInput(): Boolean = {
    notifyObservers(MainMenuEvent.ShowMessage("Exiting Dominion..."))
    false
  }
}
