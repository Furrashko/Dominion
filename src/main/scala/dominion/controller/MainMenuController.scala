package dominion.controller

import scala.annotation.tailrec
import scala.io.StdIn.readLine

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

  def run(): Unit = {

    @tailrec
    def loop(): Unit = {
      notifyObservers(MainMenuEvent.ShowMenu)

      Option(readLine()) match {
        case None =>
          notifyObservers(
            MainMenuEvent.ShowMessage("Exiting Dominion...")
          )

        case Some(input) =>
          strategies.get(input) match {
            case Some(strategy) =>
              if (strategy.execute())
                loop()

            case None =>
              val message =
                if (input.isEmpty) "Empty Input"
                else "Invalid/Unknown input"

              notifyObservers(MainMenuEvent.ShowMessage(message))
              loop()
          }
      }
    }

    loop()
  }
}