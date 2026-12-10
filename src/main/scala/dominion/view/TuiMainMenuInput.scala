package dominion.view

import dominion.controller.MainMenuControllerApi
import scala.annotation.tailrec
import scala.io.StdIn.readLine

/** Reads main-menu commands from the console and forwards them to the controller. */
final class TuiMainMenuInput(controller: MainMenuControllerApi) extends Runnable:

  override def run(): Unit = {
    @tailrec
    def loop(): Unit = {
      controller.showMenu()
      Option(readLine()) match {
        case None =>
          controller.handleEndOfInput()
        case Some(input) =>
          if (controller.handleInput(input)) loop()
      }
    }

    loop()
  }
