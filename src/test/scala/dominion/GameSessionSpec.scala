package dominion

import dominion.controller.GameControllerApi
import dominion.model.*
import dominion.util.{GameGui, PlaySet, TestConsole}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import java.io.{IOException, Reader}
import java.util.concurrent.atomic.{AtomicInteger, AtomicReference}
import scala.Console

class GameSessionSpec extends AnyWordSpec with Matchers {

  private final class TestGameGui extends GameGui {
    private val controllers =
      new AtomicReference(Vector.empty[GameControllerApi])
    private val closeCount = new AtomicInteger(0)

    override def open(
      controller: GameControllerApi,
      interactiveDecisions: DecisionProvider
    ): Unit = {
      controller.setDecisionProvider(interactiveDecisions)
      controllers.updateAndGet(existing => existing :+ controller)
    }

    override def close(): Unit =
      closeCount.incrementAndGet()

    def openedControllers: Vector[GameControllerApi] = controllers.get()
    def closes: Int = closeCount.get()
  }

  private final class FailingReader extends Reader {
    override def read(buffer: Array[Char], offset: Int, length: Int): Int =
      throw new IOException("read failed")

    override def close(): Unit = ()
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

    "clean up the TUI and GUI when input fails" in {
      val gui = new TestGameGui

      val (error, _) = TestConsole.capture {
        Console.withIn(new FailingReader) {
          intercept[IOException] {
            new GameSession(gui).launch(createGame())
          }
        }
      }

      error.getMessage shouldBe "read failed"
      gui.openedControllers should have size 1
      gui.closes shouldBe 1
    }
  }
}
