package dominion

import dominion.controller.*
import dominion.controller.impl.{GameLauncher, GameSetupPort, InitGameController, InitGameEvent, InitGameUi, MainMenuController, MenuStrategyFactory}
import dominion.model.*
import dominion.util.{ConsoleIO, GameGui, PlaySet, TestConsole}
import dominion.view.{TuiGameInput, TuiMainMenuInput}
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class ComponentBoundarySpec extends AnyWordSpec with Matchers with MockFactory:

  private def createGame(): GameModel =
    GameFactory.create(2, GameMode.StandardDeck, Some(PlaySet.FirstGame))

  "TuiGameInput" should {
    "interact through the command-controller API" in {
      val controller = mock[GameCommandControllerApi]
      (() => controller.showInitialState()).expects().once()
      (() => controller.showPrompt()).expects().once()
      controller.execute.expects("quit").returns(false).once()

      TestConsole.withInput("quit\n")(new TuiGameInput(controller, ConsoleIO.system).run())
    }
  }

  "TuiMainMenuInput" should {
    "interact with the controller only through MainMenuControllerApi" in {
      val controller = mock[MainMenuControllerApi]
      (() => controller.showMenu()).expects().once()
      controller.handleInput.expects("exit").returns(false).once()

      TestConsole.withInput("exit\n")(new TuiMainMenuInput(controller, ConsoleIO.system).run())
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

      (() => initGameUi.configure()).expects().returns(Some(game)).once()
      launcher.launch.expects(game).once()

      val controller = new MainMenuController(MenuStrategyFactory.create(initGameUi, launcher))
      controller.handleInput("1") shouldBe true
    }
  }

  "GameSession" should {
    "open and close the GUI through the GameGui interface" in {
      val gui = mock[GameGui]
      gui.open.expects(*, *).once()
      (() => gui.close()).expects().once()

      TestConsole.capture {
        TestConsole.withInput("quit\n") {
          new GameSession(gui, DecisionProvider.default, ConsoleIO.system).launch(createGame())
        }
      }
    }
  }

  "The component APIs" should {
    "hide PlayTable from the public model interface" in {
      val methodNames = classOf[GameModel].getMethods.map(_.getName).toSet

      methodNames should contain("supplyPiles")
      methodNames should not contain "playTable"
    }

    "separate command methods from the core game-controller API" in {
      val coreMethods = classOf[GameControllerApi].getMethods.map(_.getName).toSet
      val commandMethods =
        classOf[GameCommandControllerApi].getMethods.map(_.getName).toSet

      coreMethods should not contain "execute"
      coreMethods should not contain "showInitialState"
      commandMethods should contain("execute")
      commandMethods should contain("showInitialState")
    }
  }

  "InitGameController" should {
    "use its injected setup port to list available play sets" in {
      val setup = new GameSetupPort:
        override val availablePlaySets: Vector[PlaySet] =
          Vector(PlaySet.FirstGame)

        override def createGame(
          playerCount: Int,
          gameMode: GameMode,
          playSet: Option[PlaySet]
        ): GameModel =
          throw new UnsupportedOperationException("Not used by this test")

      val controller = new InitGameController(setup)
      val observer = new dominion.util.Observer[InitGameEvent] {
        override def update(event: InitGameEvent): Unit = ()
      }
      controller.addObserver(observer)

      controller.submitPlayerCount("4") shouldBe Some(4)
    }
  }
