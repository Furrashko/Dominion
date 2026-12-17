package dominion.view

import dominion.controller.InitGameControllerApi
import dominion.util.ConsoleIO
import dominion.model.GameModel
import scala.annotation.tailrec

/** Reads player count and PlaySet from the console while the controller validates them. */
final class TuiInitGameInput(controller: InitGameControllerApi, console: ConsoleIO):

  def run(): Option[GameModel] = {
    controller.requestPlayerCount()
    readPlayerCount().flatMap(readPlaySet)
  }

  private def readPlayerCount(): Option[Int] = {
    @tailrec
    def loop(): Option[Int] =
      Option(console.readLine()) match {
        case None => None
        case Some(input) =>
          controller.submitPlayerCount(input) match {
            case some @ Some(_) => some
            case None => loop()
          }
      }

    loop()
  }

  private def readPlaySet(playerCount: Int): Option[GameModel] = {
    @tailrec
    def loop(): Option[GameModel] =
      Option(console.readLine()) match {
        case None => None
        case Some(input) =>
          controller.submitPlaySet(input, playerCount) match {
            case some @ Some(_) => some
            case None => loop()
          }
      }

    loop()
  }
