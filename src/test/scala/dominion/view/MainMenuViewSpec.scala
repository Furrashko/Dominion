
package dominion.view

import dominion.controller.MainMenuEvent
import dominion.util.TestConsole
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class MainMenuViewSpec extends AnyWordSpec with Matchers {

  private def update(event: MainMenuEvent): String = {
    val view = new MainMenuView
    val (_, output) = TestConsole.capture(view.update(event))
    output
  }

  "MainMenuView.update" should {

    "show the complete main menu when receiving ShowMenu" in {
      val output = update(MainMenuEvent.ShowMenu)

      output should include("-- Choose Game-mode: --")
      output should include("Type 0 for Cheat Mode.")
      output should include("Type 1 for Starter Deck.")
      output should include("Type \"help\" to get help.")
      output should include("Type \"exit\" to terminate the session.")
      output.linesIterator.count(_.nonEmpty) shouldBe 5
    }

    "show a custom message when receiving ShowMessage" in {
      update(MainMenuEvent.ShowMessage("Test message")) shouldBe
        "Test message\n"
    }

    "show an empty message when receiving ShowMessage with empty content" in {
      update(MainMenuEvent.ShowMessage("")) shouldBe "\n"
    }

    "handle multiple events in the correct order" in {
      val view = new MainMenuView
      val (_, output) = TestConsole.capture {
        view.update(MainMenuEvent.ShowMenu)
        view.update(MainMenuEvent.ShowMessage("Test"))
        view.update(MainMenuEvent.ShowMessage(""))
      }

      output should include("Choose Game-mode")
      output should endWith("Test\n\n")
    }
  }
}
