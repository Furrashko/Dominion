package dominion.view

import dominion.controller.MainMenuControllerApi
import dominion.controller.impl.MainMenuEvent
import dominion.util.Observer

class MainMenuView(controller: MainMenuControllerApi) extends Observer[MainMenuEvent] {

  controller.addObserver(this)

  override def update(event: MainMenuEvent): Unit = {
    event match {
      case MainMenuEvent.ShowMenu =>
        showMenu()

      case MainMenuEvent.ShowMessage(message) =>
        showMessage(message)
    }
  }

  private def showMenu(): Unit = {
    println(
      """
        |-- Choose Game-mode: --
        |Type 0 for Cheat Mode.
        |Type 1 for Starter Deck.
        |Type "help" to get help.
        |Type "exit" to terminate the session.
        |""".stripMargin
    )
  }

  private def showMessage(message: String): Unit =
    println(message)
}