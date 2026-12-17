
package dominion.view

import dominion.controller.impl.{GameController, GameControllerEvent}
import dominion.model.*
import dominion.util.{ConsoleIO, CollectingObserver, PlaySet, TestConsole}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class TuiGameInputSpec extends AnyWordSpec with Matchers {

  private type TestObserver = CollectingObserver[GameControllerEvent]

  private def createGame(): GameModel =
    GameFactory.create(2, GameMode.StandardDeck, Some(PlaySet.FirstGame))

  private def createController(): (GameController, TestObserver) = {
    val controller = new GameController(createGame(), DecisionProvider.default)
    val observer = new CollectingObserver[GameControllerEvent]
    controller.addObserver(observer)
    (controller, observer)
  }

  "TuiGameInput" should {

    "publish the initial view state and execute commands until quit" in {
      val (controller, observer) = createController()

      TestConsole.withInput("status\nquit\n") {
        new TuiGameInput(controller, ConsoleIO.system).run()
      }

      observer.events shouldBe List(
        GameControllerEvent.ShowInitialState,
        GameControllerEvent.ShowPrompt("1/Action >"),
        GameControllerEvent.ShowGame,
        GameControllerEvent.ShowPrompt("1/Action >")
      )
    }

    "stop the input loop when input reaches EOF" in {
      val (controller, observer) = createController()

      TestConsole.withInput("") {
        new TuiGameInput(controller, ConsoleIO.system).run()
      }

      observer.events shouldBe List(
        GameControllerEvent.ShowInitialState,
        GameControllerEvent.ShowPrompt("1/Action >")
      )
    }

    "forward commands to the controller" in {
      val (controller, _) = createController()

      TestConsole.withInput("phase\nquit\n") {
        new TuiGameInput(controller, ConsoleIO.system).run()
      }

      controller.game.currentPhase shouldBe TurnPhase.Buy
    }
  }
}
