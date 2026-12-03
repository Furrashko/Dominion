package dominion

import dominion.controller.GameController
import dominion.model.*
import dominion.util.{PlaySet, TestConsole}
import dominion.view.GameGui
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import java.util.concurrent.atomic.{AtomicInteger, AtomicReference}

class GameSessionSpec extends AnyWordSpec with Matchers {

  private final class TestGameGui extends GameGui {
    private val controllers =
      new AtomicReference(Vector.empty[GameController])
    private val closeCount = new AtomicInteger(0)

    override def open(
      controller: GameController,
      interactiveDecisions: DecisionProvider
    ): Unit = {
      controller.setDecisionProvider(interactiveDecisions)
      controllers.updateAndGet(existing => existing :+ controller)
    }

    override def close(): Unit =
      closeCount.incrementAndGet()

    def openedControllers: Vector[GameController] = controllers.get()
    def closes: Int = closeCount.get()
  }

  private def createGame(): Game =
    new Game(
      Vector(Player(1), Player(2)),
      GameMode.StandardDeck,
      Some(PlaySet.FirstGame)
    )

  "GameSession" should {

    "launch a TUI game and render its initial state" in {
      val gui = new TestGameGui

      val (_, output) = TestConsole.capture {
        TestConsole.withInput("quit\n") {
          new GameSession(gui).launch(createGame())
        }
      }

      output should include("Game successfully initialized.")
      output should include("Players: 2")
      output should include("DOMINION")
      output should include("Befehle:")
      gui.openedControllers should have size 1
      gui.closes shouldBe 1
    }
  }
}
