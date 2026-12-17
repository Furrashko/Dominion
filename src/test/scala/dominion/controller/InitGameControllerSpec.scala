
package dominion.controller

import dominion.controller.impl.{GameSetupPort, InitGameController, InitGameEvent}
import dominion.model.*
import dominion.model.playset.PlaySetCatalog
import dominion.util.{ConsoleIO, CollectingObserver, PlaySet, TestConsole}
import dominion.view.TuiInitGameInput
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class InitGameControllerSpec extends AnyWordSpec with Matchers {

  private type TestObserver = CollectingObserver[InitGameEvent]

  private def runController(input: String): (Option[GameModel], TestObserver) = {
    val instance = new InitGameController(GameSetupPort.default)
    val observer = new CollectingObserver[InitGameEvent]
    instance.addObserver(observer)

    val result = TestConsole.withInput(input)(new TuiInitGameInput(instance, ConsoleIO.system).run())
    (result, observer)
  }

  "InitGameController.parseNumberInput" should {

    "accept a number within the allowed range" in {
      InitGameController.parseNumberInput("5", 2, 8) shouldBe Some(5)
    }

    "accept the minimum value" in {
      InitGameController.parseNumberInput("2", 2, 8) shouldBe Some(2)
    }

    "accept the maximum value" in {
      InitGameController.parseNumberInput("8", 2, 8) shouldBe Some(8)
    }

    "reject a number below the minimum" in {
      InitGameController.parseNumberInput("1", 2, 8) shouldBe None
    }

    "reject a number above the maximum" in {
      InitGameController.parseNumberInput("9", 2, 8) shouldBe None
    }

    "reject non-numeric input" in {
      InitGameController.parseNumberInput("abc", 2, 8) shouldBe None
    }

    "reject an empty string" in {
      InitGameController.parseNumberInput("", 2, 8) shouldBe None
    }

    "reject decimal input" in {
      InitGameController.parseNumberInput("2.5", 2, 8) shouldBe None
    }

    "reject whitespace around a number" in {
      InitGameController.parseNumberInput(" 5 ", 2, 8) shouldBe None
    }

    "reject negative input" in {
      InitGameController.parseNumberInput("-1", 2, 8) shouldBe None
    }
  }

  "InitGameController.createGame" should {

    "create a game with two players" in {
      val instance = new InitGameController(GameSetupPort.default)

      val game = instance.createGame(
        2,
        GameMode.StandardDeck,
        Some(PlaySet.FirstGame)
      )

      game.players should have size 2
      game.players.map(_.id) shouldBe Vector(1, 2)
      game.gameMode shouldBe GameMode.StandardDeck
      game.playSet shouldBe Some(PlaySet.FirstGame)
    }

    "create a game with eight players" in {
      val instance = new InitGameController(GameSetupPort.default)

      val game = instance.createGame(
        8,
        GameMode.CheatMode,
        None
      )

      game.players should have size 8
      game.players.map(_.id) shouldBe (1 to 8).toVector
      game.gameMode shouldBe GameMode.CheatMode
      game.playSet shouldBe Some(PlaySet.FirstGame)
    }

    "deal five initial cards to every player" in {
      val instance = new InitGameController(GameSetupPort.default)

      val game = instance.createGame(
        4,
        GameMode.StandardDeck,
        Some(PlaySet.FirstGame)
      )

      all(game.players.map(_.handSize)) shouldBe 5
    }

    "leave five cards in every player's draw pile" in {
      val instance = new InitGameController(GameSetupPort.default)

      val game = instance.createGame(
        4,
        GameMode.StandardDeck,
        Some(PlaySet.FirstGame)
      )

      all(game.players.map(_.deckSize)) shouldBe 5
    }

    "create independent player instances" in {
      val instance = new InitGameController(GameSetupPort.default)

      val game = instance.createGame(
        2,
        GameMode.StandardDeck,
        None
      )

      (game.players(0) eq game.players(1)) shouldBe false
    }

    "reject fewer than two players" in {
      val instance = new InitGameController(GameSetupPort.default)

      an[IllegalArgumentException] should be thrownBy {
        instance.createGame(1, GameMode.StandardDeck, None)
      }
    }

    "reject more than eight players" in {
      val instance = new InitGameController(GameSetupPort.default)

      an[IllegalArgumentException] should be thrownBy {
        instance.createGame(9, GameMode.StandardDeck, None)
      }
    }
  }

  "TuiInitGameInput" should {

    "create a game with valid player count and playset input" in {
      val (result, observer) = runController("4\n0\n")

      result shouldBe defined
      result.get.players should have size 4
      result.get.playSet shouldBe Some(PlaySet.FirstGame)
      result.get.gameMode shouldBe GameMode.StandardDeck

      observer.events should contain(
        InitGameEvent.PlayerCountSelected(4)
      )

      observer.events should contain(
        InitGameEvent.PlaySetSelected(PlaySet.FirstGame)
      )
    }

    "create a game with the minimum player count" in {
      val (result, _) = runController("2\n0\n")

      result.get.players should have size 2
    }

    "create a game with the maximum player count" in {
      val (result, _) = runController("8\n0\n")

      result.get.players should have size 8
    }

    "publish an invalid input event and retry after invalid player count" in {
      val (result, observer) = runController("abc\n1\n3\n0\n")

      result.get.players should have size 3

      observer.events should contain(
        InitGameEvent.InvalidInput(2, 8)
      )
    }

    "publish an invalid event for an unavailable PlaySet" in {
      val (result, observer) = runController("2\n1\n0\n")

      result shouldBe defined
      result.get.playSet shouldBe Some(PlaySet.FirstGame)

      observer.events should contain(
        InitGameEvent.InvalidPlaySetInput(
          PlaySetCatalog.availablePlaySets.map(_.id)
        )
      )
    }

    "reject an unavailable PlaySet identifier" in {
      val (result, observer) = runController("2\n999\n0\n")

      result shouldBe defined

      observer.events.count {
        case InitGameEvent.InvalidPlaySetInput(_) => true
        case _ => false
      } shouldBe 1
    }

    "reject non-numeric PlaySet input" in {
      val (result, observer) = runController("2\ninvalid\n0\n")

      result shouldBe defined

      observer.events should contain(
        InitGameEvent.InvalidPlaySetInput(
          PlaySetCatalog.availablePlaySets.map(_.id)
        )
      )
    }

    "publish the initial prompt events in the correct order" in {
      val (_, observer) = runController("2\n0\n")

      observer.events.take(4) shouldBe Vector(
        InitGameEvent.ShowPlayerCountPrompt,
        InitGameEvent.PlayerCountSelected(2),
        InitGameEvent.ShowPlaySetSelection,
        InitGameEvent.ShowPlaySets(PlaySetCatalog.availablePlaySets)
      )
    }

    "publish the selected PlaySet as the last event" in {
      val (_, observer) = runController("2\n0\n")

      observer.events.last shouldBe
        InitGameEvent.PlaySetSelected(PlaySet.FirstGame)
    }

    "return None when player count input reaches EOF" in {
      val (result, observer) = runController("")

      result shouldBe None

      observer.events shouldBe Vector(
        InitGameEvent.ShowPlayerCountPrompt
      )
    }

    "return None when PlaySet input reaches EOF" in {
      val (result, observer) = runController("2\n")

      result shouldBe None

      observer.events should contain(
        InitGameEvent.ShowPlaySets(PlaySetCatalog.availablePlaySets)
      )

      observer.events should not contain
        InitGameEvent.PlaySetSelected(PlaySet.FirstGame)
    }

    "not create a game when player count input is invalid and terminates" in {
      val (result, _) = runController("invalid\n")

      result shouldBe None
    }
  }
}
