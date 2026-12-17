package dominion.view

import dominion.controller.MainMenuControllerApi
import dominion.util.ConsoleIO
import scala.annotation.tailrec

/** Reads main-menu commands from the console and forwards them to the controller. */
final class TuiMainMenuInput(controller: MainMenuControllerApi, console: ConsoleIO) extends Runnable:

  override def run(): Unit = {
    @tailrec
    def loop(): Unit = {
      controller.showMenu()
      Option(console.readLine()) match {
        case None =>
          controller.handleEndOfInput()
        case Some(input) =>
          if (controller.handleInput(input)) loop()
      }
    }

    loop()
  }
