
package dominion.controller

import dominion.model.*
import dominion.util.{Observer, PlaySet, TestConsole}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class MainMenuControllerSpec extends AnyWordSpec with Matchers {

  private class TestObserver extends Observer[MainMenuEvent] {
    var events = Vector.empty[MainMenuEvent]

    override def update(event: MainMenuEvent): Unit = {
      events :+= event
    }
  }

  private def runController(
                             input: String,
                             startGame: Game => Unit = _ => ()
                           ): (String, TestObserver) = {
    val observer = new TestObserver
    val controller = new MainMenuController(startGame)
    controller.addObserver(observer)

    val (_, output) = TestConsole.capture {
      TestConsole.withInput(input)(controller.run())
    }

    (output, observer)
  }

  "MainMenuController.run" should {

    "display the menu before reading input" in {
      val (_, observer) = runController("exit\n")

      observer.events.head shouldBe MainMenuEvent.ShowMenu
    }

    "exit when the user enters exit" in {
      val (output, observer) = runController("exit\n")

      output should include("Exiting Dominion...")
      observer.events should contain(MainMenuEvent.ShowMenu)
    }

    "exit when the input reaches EOF" in {
      val (_, observer) = runController("")

      observer.events shouldBe Vector(
        MainMenuEvent.ShowMenu,
        MainMenuEvent.ShowMessage("Exiting Dominion...")
      )
    }

    "display the help message and return to the menu" in {
      val (output, observer) = runController("help\nexit\n")

      output should include("print help... feature coming soon™")

      observer.events.count(_ == MainMenuEvent.ShowMenu) shouldBe 2
    }

    "select Cheat Mode and return to the menu" in {
      val (output, observer) = runController("0\nexit\n")

      output should include("Cheat Mode selected.")

      observer.events.count(_ == MainMenuEvent.ShowMenu) shouldBe 2
    }

    "show an error for unknown input" in {
      val (_, observer) = runController("unknown\nexit\n")

      observer.events should contain(
        MainMenuEvent.ShowMessage("Invalid/Unknown input")
      )
    }

    "show an error for empty input" in {
      val (_, observer) = runController("\nexit\n")

      observer.events should contain(
        MainMenuEvent.ShowMessage("Empty Input")
      )
    }

    "start a standard game and pass it to the callback" in {
      var startedGames = Vector.empty[Game]

      runController("1\n4\n0\nexit\n", game => startedGames :+= game)

      startedGames should have size 1
      startedGames.head.players should have size 4
      startedGames.head.gameMode shouldBe GameMode.StandardDeck
      startedGames.head.playSet shouldBe Some(PlaySet.FirstGame)
    }

    "return to the menu when standard game initialization is cancelled at player count" in {
      var startedGames = Vector.empty[Game]

      runController("1\n", game => startedGames :+= game)

      startedGames shouldBe empty
    }

    "return to the menu when standard game initialization is cancelled at playset selection" in {
      var startedGames = Vector.empty[Game]

      runController("1\n2\n", game => startedGames :+= game)

      startedGames shouldBe empty
    }
  }
}
