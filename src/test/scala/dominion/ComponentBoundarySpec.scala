package dominion

import dominion.controller.*
import dominion.model.*
import dominion.util.{GameGui, PlaySet, TestConsole}
import dominion.view.{TuiGameInput, TuiMainMenuInput}
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec
import scala.annotation.nowarn

/** Verifies the component boundaries with ScalaMock instead of real adapters. */
@nowarn("msg=The trailing ` _`")
class ComponentBoundarySpec extends AnyWordSpec with Matchers with MockFactory {

  private def createGame(): GameModel =
    new Game(
      Vector(Player(1), Player(2)),
      GameMode.StandardDeck,
      Some(PlaySet.FirstGame)
    )

  "TuiGameInput" should {

    "interact with the controller only through GameControllerApi" in {
      val controller = mock[GameControllerApi]
      (controller.showInitialState _).expects().once()
      (controller.showPrompt _).expects().once()
      (controller.execute _).expects("quit").returning(false).once()

      TestConsole.withInput("quit\n")(new TuiGameInput(controller).run())
    }
  }

  "TuiMainMenuInput" should {

    "interact with the controller only through MainMenuControllerApi" in {
      val controller = mock[MainMenuControllerApi]
      (controller.showMenu _).expects().once()
      (controller.handleInput _).expects("exit").returning(false).once()

      TestConsole.withInput("exit\n")(new TuiMainMenuInput(controller).run())
    }
  }

  "InitGameUi.noop" should {

    "return no game" in {
      InitGameUi.noop.configure() shouldBe None
    }
  }

  "MainMenuController" should {

    "launch a configured game through the GameLauncher interface" in {
      val launcher = mock[GameLauncher]
      val initGameUi = mock[InitGameUi]
      val game = createGame()

      (initGameUi.configure _).expects().returning(Some(game)).once()
      (launcher.launch _).expects(game).once()

      val controller = new MainMenuController(launcher, initGameUi)
      controller.handleInput("1") shouldBe true
    }
  }

  "GameSession" should {

    "open and close the GUI through the GameGui interface" in {
      val gui = mock[GameGui]
      (gui.open _).expects(*, *).once()
      (gui.close _).expects().once()

      TestConsole.capture {
        TestConsole.withInput("quit\n") {
          new GameSession(gui).launch(createGame())
        }
      }
    }
  }
}
