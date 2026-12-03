package dominion

import dominion.model.*
import dominion.util.{PlaySet, TestConsole}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class GameSessionSpec extends AnyWordSpec with Matchers {

  private def createGame(): Game =
    new Game(
      Vector(Player(1), Player(2)),
      GameMode.StandardDeck,
      Some(PlaySet.FirstGame)
    )

  "GameSession" should {

    "launch a TUI game and render its initial state" in {
      val (_, output) = TestConsole.capture {
        TestConsole.withInput("quit\n") {
          new GameSession().launch(createGame())
        }
      }

      output should include("Game successfully initialized.")
      output should include("Players: 2")
      output should include("DOMINION")
      output should include("Befehle:")
    }
  }
}
