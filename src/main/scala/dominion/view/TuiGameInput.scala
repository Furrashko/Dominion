package dominion.view

import dominion.controller.GameCommandControllerApi
import scala.annotation.tailrec
import scala.io.StdIn.readLine

/**
 * Reads game commands from the console and forwards them to the controller.
 *
 * The controller owns no input loop, so a GUI can be attached to the same
 * controller without competing for stdin.
 */
final class TuiGameInput(controller: GameCommandControllerApi) extends Runnable:

  override def run(): Unit = {
    controller.showInitialState()

    @tailrec
    def loop(): Unit =
      controller.showPrompt()
      Option(readLine()) match {
        case Some(line) if controller.execute(line) => loop()
        case _ => ()
      }

    loop()
  }
