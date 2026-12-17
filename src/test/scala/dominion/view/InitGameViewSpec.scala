
package dominion.view

import dominion.controller.impl.{GameSetupPort, InitGameController, InitGameEvent}
import dominion.model.playset.PlaySetCatalog
import dominion.util.{ConsoleIO, PlaySet, TestConsole}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class InitGameViewSpec extends AnyWordSpec with Matchers {

  private def outputFor(event: InitGameEvent): Vector[String] = {
    val view = new InitGameView(new InitGameController(GameSetupPort.default), ConsoleIO.system)
    val (_, output) = TestConsole.capture(view.update(event))
    output.linesIterator.filter(_.nonEmpty).toVector
  }

  "InitGameView" should {

    "show the player count prompt" in {
      outputFor(InitGameEvent.ShowPlayerCountPrompt) shouldBe
        Vector("Number of Players:")
    }

    "show the selected player count" in {
      outputFor(InitGameEvent.PlayerCountSelected(4)) shouldBe
        Vector("Number of Players selected: 4")
    }

    "show the playset selection prompt" in {
      outputFor(InitGameEvent.ShowPlaySetSelection) shouldBe
        Vector("Select Playset:")
    }

    "show only available PlaySets" in {
      outputFor(InitGameEvent.ShowPlaySets(PlaySetCatalog.availablePlaySets)) shouldBe
        PlaySetCatalog.availablePlaySets.map { playSet =>
          s"${playSet.id}: ${playSet.displayName}"
        }
    }

    "show the selected PlaySet" in {
      outputFor(InitGameEvent.PlaySetSelected(PlaySet.FirstGame)) shouldBe
        Vector(s"Playset selected: ${PlaySet.FirstGame.displayName}")
    }

    "show an invalid input message" in {
      outputFor(InitGameEvent.InvalidInput(2, 8)) shouldBe
        Vector("Invalid input! Enter an integer between 2 and 8.")
    }

    "show invalid PlaySet input with available identifiers" in {
      outputFor(
        InitGameEvent.InvalidPlaySetInput(Vector(0, 2, 4))
      ) shouldBe Vector(
        "Invalid PlaySet. Available PlaySet IDs: 0, 2, 4"
      )
    }

    "show none when no PlaySets are available" in {
      outputFor(
        InitGameEvent.InvalidPlaySetInput(Vector.empty)
      ) shouldBe Vector(
        "Invalid PlaySet. Available PlaySet IDs: none"
      )
    }

    "show a message when no complete PlaySets are available" in {
      outputFor(InitGameEvent.ShowPlaySets(Vector.empty)) shouldBe
        Vector("No complete PlaySets are currently available.")
    }
  }
}
