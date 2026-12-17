
package dominion.controller

import dominion.controller.impl.{GameLauncher, GameSetupPort, InitGameUi, MainMenuController, MainMenuEvent, MenuStrategyFactory}
import dominion.model.*
import dominion.util.{ConsoleIO, CollectingObserver, PlaySet, TestConsole}
import dominion.view.{MainMenuView, TuiInitGameUi, TuiMainMenuInput}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class MainMenuControllerSpec extends AnyWordSpec with Matchers {

  private type TestObserver = CollectingObserver[MainMenuEvent]

  private def runController(
                             input: String,
                             launcher: GameLauncher = GameLauncher.noop,
                             initGameUi: InitGameUi = new TuiInitGameUi(GameSetupPort.default, ConsoleIO.system)
                           ): (String, TestObserver) = {
    val observer = new CollectingObserver[MainMenuEvent]
    val controller = new MainMenuController(MenuStrategyFactory.create(initGameUi, launcher))
    controller.addObserver(observer)
    val _ = new MainMenuView(controller, ConsoleIO.system)

    val (_, output) = TestConsole.capture {
      TestConsole.withInput(input)(new TuiMainMenuInput(controller, ConsoleIO.system).run())
    }

    (output, observer)
  }

  private def collectingLauncher(
                                  games: java.util.concurrent.atomic.AtomicReference[Vector[GameModel]]
                                ): GameLauncher =
    new GameLauncher {
      override def launch(game: GameModel): Unit =
        games.updateAndGet(existing => existing :+ game)
    }

  "TuiMainMenuInput" should {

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

    "start a standard game and pass it to the launcher" in {
      val startedGames =
        new java.util.concurrent.atomic.AtomicReference(Vector.empty[GameModel])

      runController("1\n4\n0\nexit\n", collectingLauncher(startedGames))

      val games = startedGames.get()
      games should have size 1
      games.head.players should have size 4
      games.head.gameMode shouldBe GameMode.StandardDeck
      games.head.playSet shouldBe Some(PlaySet.FirstGame)
    }

    "return to the menu when standard game initialization is cancelled at player count" in {
      val startedGames =
        new java.util.concurrent.atomic.AtomicReference(Vector.empty[GameModel])

      runController("1\n", collectingLauncher(startedGames))

      startedGames.get() shouldBe empty
    }

    "return to the menu when standard game initialization is cancelled at playset selection" in {
      val startedGames =
        new java.util.concurrent.atomic.AtomicReference(Vector.empty[GameModel])

      runController("1\n2\n", collectingLauncher(startedGames))

      startedGames.get() shouldBe empty
    }
  }
}
