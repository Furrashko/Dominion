package dominion.view

import dominion.controller.InitGameController
import dominion.model.Game
import scala.annotation.tailrec
import scala.io.StdIn.readLine

/** Reads player count and PlaySet from the console while the controller validates them. */
final class TuiInitGameInput(controller: InitGameController):

  def run(): Option[Game] = {
    controller.requestPlayerCount()
    readPlayerCount().flatMap(readPlaySet)
  }

  private def readPlayerCount(): Option[Int] = {
    @tailrec
    def loop(): Option[Int] =
      Option(readLine()) match {
        case None => None
        case Some(input) =>
          controller.submitPlayerCount(input) match {
            case some @ Some(_) => some
            case None => loop()
          }
      }

    loop()
  }

  private def readPlaySet(playerCount: Int): Option[Game] = {
    @tailrec
    def loop(): Option[Game] =
      Option(readLine()) match {
        case None => None
        case Some(input) =>
          controller.submitPlaySet(input, playerCount) match {
            case some @ Some(_) => some
            case None => loop()
          }
      }

    loop()
  }
