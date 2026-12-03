package dominion.view

import dominion.controller.{GameController, GameControllerEvent}
import dominion.model.*
import dominion.util.{Observer, PlaySet, TestConsole}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class TuiGameInputSpec extends AnyWordSpec with Matchers {

  private class TestObserver extends Observer[GameControllerEvent] {
    var events = Vector.empty[GameControllerEvent]

    override def update(event: GameControllerEvent): Unit =
      events :+= event
  }

  private def createGame(): Game =
    new Game(
      Vector(Player(1), Player(2)),
      GameMode.StandardDeck,
      Some(PlaySet.FirstGame)
    )

  private def createController(): (GameController, TestObserver) = {
    val controller = new GameController(createGame())
    val observer = new TestObserver
    controller.addObserver(observer)
    (controller, observer)
  }

  "TuiGameInput" should {

    "publish the initial view state and execute commands until quit" in {
      val (controller, observer) = createController()

      TestConsole.withInput("status\nquit\n")(new TuiGameInput(controller).run())

      observer.events.head shouldBe GameControllerEvent.ShowHelp
      observer.events(1) shouldBe GameControllerEvent.ShowGame
      observer.events.count(_ == GameControllerEvent.ShowGame) shouldBe 2
      observer.events.count {
        case GameControllerEvent.ShowPrompt(_) => true
        case _ => false
      } shouldBe 2
    }

    "stop the input loop when input reaches EOF" in {
      val (controller, observer) = createController()

      TestConsole.withInput("")(new TuiGameInput(controller).run())

      observer.events.count {
        case GameControllerEvent.ShowPrompt(_) => true
        case _ => false
      } shouldBe 1
    }

    "forward commands to the controller" in {
      val (controller, _) = createController()

      TestConsole.withInput("phase\nquit\n")(new TuiGameInput(controller).run())

      controller.game.currentPhase shouldBe TurnPhase.Buy
    }
  }
}
