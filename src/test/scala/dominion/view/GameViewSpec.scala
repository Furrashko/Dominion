
package dominion.view

import dominion.controller.{GameController, GameControllerEvent}
import dominion.model.*
import dominion.model.actioncard.Smithy
import dominion.util.{PlaySet, TestConsole}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class GameViewSpec extends AnyWordSpec with Matchers {

  private def createGame(): Game =
    new Game(
      Vector(Player(1), Player(2)),
      GameMode.StandardDeck,
      Some(PlaySet.FirstGame)
    )

  private def withView[A](input: String = "")(body: GameView => A): (A, String) =
    withControllerView(new GameController(createGame()), input)(body)

  private def withControllerView[A](
    controller: GameController,
    input: String = ""
  )(body: GameView => A): (A, String) =
    TestConsole.capture {
      TestConsole.withInput(input) {
        body(new GameView(controller))
      }
    }

  "GameView" should {

    "register itself with a controller" in {
      val controller = new GameController(createGame())

      val (_, output) = withControllerView(controller) { _ =>
        controller.execute("status")
      }

      output should include("DOMINION")
    }

    "detach itself from the controller" in {
      val controller = new GameController(createGame())

      val (_, output) = withControllerView(controller) { view =>
        view.detach()
        controller.execute("status")
      }

      output shouldBe ""
    }

    "render the current game" in {
      val controller = new GameController(createGame())

      val (_, output) = withControllerView(controller)(_.render())

      output should include("DOMINION")
    }

    "render the supply" in {
      val controller = new GameController(createGame())

      val (_, output) = withControllerView(controller)(_.renderSupply())

      output should include("VORRAT")
    }

    "show help when receiving ShowHelp" in {
      val (_, output) = withView()(_.update(GameControllerEvent.ShowHelp))

      output should include("undo")
      output should include("redo")
      output should include("play")
    }

    "show the game when receiving ShowGame" in {
      val controller = new GameController(createGame())

      val (_, output) = withControllerView(controller) { view =>
        view.update(GameControllerEvent.ShowGame)
      }

      output should include("DOMINION")
    }

    "show a prompt" in {
      val (_, output) = withView()(
        _.update(GameControllerEvent.ShowPrompt("Prompt"))
      )

      output shouldBe "Prompt\n"
    }

    "show a message" in {
      val (_, output) = withView()(
        _.update(GameControllerEvent.ShowMessage("Message"))
      )

      output shouldBe "Message\n"
    }

    "render when the game is updated" in {
      val controller = new GameController(createGame())

      val (_, output) = withControllerView(controller) { view =>
        view.update(
          GameControllerEvent.GameChanged(GameUpdated("test"))
        )
      }

      output should include("DOMINION")
    }

    "not render when the game state is restored" in {
      val controller = new GameController(createGame())

      val (_, output) = withControllerView(controller) { view =>
        view.update(
          GameControllerEvent.GameChanged(GameStateRestored)
        )
      }

      output shouldBe ""
    }

    "ignore other game events" in {
      val controller = new GameController(createGame())

      val (_, output) = withControllerView(controller) { view =>
        view.update(
          GameControllerEvent.GameChanged(
            TurnPhaseChanged(controller.game.currentPlayer, TurnPhase.Buy)
          )
        )
      }

      output shouldBe ""
    }

    "choose the requested cards to discard" in {
      val cards = List(
        BasicCards.copper,
        BasicCards.silver,
        BasicCards.gold
      )

      val (selected, _) = withView("1,3") { view =>
        view.chooseCardsToDiscard(Player(1), cards, 2)
      }

      selected shouldBe List(cards(0), cards(2))
    }

    "retry invalid discard selections" in {
      val cards = List(BasicCards.copper, BasicCards.silver)

      val (selected, output) = withView("1,1\n1,2") { view =>
        view.chooseCardsToDiscard(Player(1), cards, 2)
      }

      selected shouldBe cards
      output should include("Ungültige Auswahl")
    }

    "use the default discard selection after input ends" in {
      val cards = List(BasicCards.copper, BasicCards.silver)

      val (selected, _) = withView("") { view =>
        view.chooseCardsToDiscard(Player(1), cards, 1)
      }

      selected shouldBe List(cards.head)
    }

    "return no cards when discard count is zero" in {
      val (selected, output) = withView() { view =>
        view.chooseCardsToDiscard(
          Player(1),
          List(BasicCards.copper),
          0
        )
      }

      selected shouldBe empty
      output shouldBe ""
    }

    "allow an empty Cellar selection" in {
      val (selected, _) = withView("\n") { view =>
        view.chooseCellarDiscards(
          Player(1),
          List(BasicCards.copper)
        )
      }

      selected shouldBe empty
    }

    "return selected Cellar discards" in {
      val cards = List(BasicCards.copper, BasicCards.silver)

      val (selected, _) = withView("2\n") { view =>
        view.chooseCellarDiscards(Player(1), cards)
      }

      selected shouldBe List(BasicCards.silver)
    }

    "return no Cellar discards after input ends" in {
      val (selected, _) = withView("") { view =>
        view.chooseCellarDiscards(
          Player(1),
          List(BasicCards.copper)
        )
      }

      selected shouldBe empty
    }

    "choose a card to trash" in {
      val cards = List(BasicCards.copper, BasicCards.silver)

      val (selected, _) = withView("2\n") { view =>
        view.chooseCardToTrash(Player(1), cards)
      }

      selected shouldBe Some(BasicCards.silver)
    }

    "allow declining to trash a card" in {
      val (selected, _) = withView("\n") { view =>
        view.chooseCardToTrash(
          Player(1),
          List(BasicCards.copper)
        )
      }

      selected shouldBe None
    }

    "return None when there are no cards to trash" in {
      val (selected, output) = withView() { view =>
        view.chooseCardToTrash(Player(1), Nil)
      }

      selected shouldBe None
      output shouldBe ""
    }

    "choose a card to gain" in {
      val cards = List(BasicCards.copper, BasicCards.silver)

      val (selected, _) = withView("2\n") { view =>
        view.chooseCardToGain(Player(1), cards, 3)
      }

      selected shouldBe Some(BasicCards.silver)
    }

    "allow declining to gain a card" in {
      val (selected, _) = withView("\n") { view =>
        view.chooseCardToGain(
          Player(1),
          List(BasicCards.copper),
          3
        )
      }

      selected shouldBe None
    }

    "return None when there are no cards to gain" in {
      val (selected, output) = withView() { view =>
        view.chooseCardToGain(Player(1), Nil, 3)
      }

      selected shouldBe None
      output shouldBe ""
    }

    "return None when gaining input ends" in {
      val (selected, _) = withView("") { view =>
        view.chooseCardToGain(
          Player(1),
          List(BasicCards.copper),
          3
        )
      }

      selected shouldBe None
    }

    "answer yes to a Moat reveal prompt" in {
      val (reveal, _) = withView("ja\n") { view =>
        view.shouldRevealMoat(Player(2))
      }

      reveal shouldBe true
    }

    "accept English yes answers to a Moat prompt" in {
      val (reveal, _) = withView("yes\n") { view =>
        view.shouldRevealMoat(Player(2))
      }

      reveal shouldBe true
    }

    "accept the short yes answer to a Moat prompt" in {
      val (reveal, _) = withView("y\n") { view =>
        view.shouldRevealMoat(Player(2))
      }

      reveal shouldBe true
    }

    "answer no to a Moat reveal prompt" in {
      val (reveal, _) = withView("n\n") { view =>
        view.shouldRevealMoat(Player(2))
      }

      reveal shouldBe false
    }

    "answer no when Moat input ends" in {
      val (reveal, _) = withView("") { view =>
        view.shouldRevealMoat(Player(2))
      }

      reveal shouldBe false
    }

    "render the hand and game resources" in {
      val game = createGame()
      game.currentPlayer.addCardToHand(BasicCards.copper)

      val rendered = GameView.render(game)

      rendered should include("Hand (1)")
      rendered should include("Copper")
      rendered should include("Aktionen:")
      rendered should include("Undo:")
      rendered should include("Redo:")
    }

    "render an empty hand" in {
      val rendered = GameView.render(createGame())

      rendered should include("(leer)")
    }

    "render played cards" in {
      val game = createGame()
      val card = new Smithy
      game.currentPlayer.addCardToHand(card)
      game.playAction(card)

      val rendered = GameView.render(game)

      rendered should include("Smithy")
    }

    "render an empty played-card area" in {
      val rendered = GameView.render(createGame())

      rendered should include("Gespielt: —")
    }

    "render supply sections" in {
      val rendered = GameView.renderSupply(createGame())

      rendered should include("Aktionskarten")
      rendered should include("Schatzkarten")
      rendered should include("Siegpunktkarten")
    }

    "render supply through the public model interface" in {
      val game = createGame()
      val rendered = GameView.renderSupply(game)

      rendered should include("Province")
      rendered should include("Copper")
      rendered should include("Aktionskarten")
    }

    "render the final score and winner when the game is over" in {
      val game = createGame()
      game.players.head.addCardToHand(BasicCards.estate)
      game.advancePhase()
      game.currentPlayer.addMoney(64)
      game.currentPlayer.addBuys(7)
      (1 to 8).foreach(_ => game.buyCard("Province"))

      val winnerLine = GameView.render(game)
        .linesIterator.find(_.contains("SPIEL BEENDET")).get

      game.isGameOver shouldBe true
      winnerLine should include("Spieler 1")
      winnerLine should include(s"${game.players.head.victoryPoints} VP")
    }

    "render every winner when the scores are tied" in {
      val game = createGame()
      game.players.foreach(_.addCardToHand(BasicCards.estate))
      game.players(1).addCardsToDeck(List.fill(8)(BasicCards.province))
      game.advancePhase()
      game.currentPlayer.addMoney(64)
      game.currentPlayer.addBuys(7)
      (1 to 8).foreach(_ => game.buyCard("Province"))

      val winnerLine = GameView.render(game)
        .linesIterator.find(_.contains("SPIEL BEENDET")).get

      game.isGameOver shouldBe true
      game.players.head.victoryPoints shouldBe game.players(1).victoryPoints
      winnerLine should include("Spieler 1")
      winnerLine should include("Spieler 2")
      winnerLine should include(s"${game.players.head.victoryPoints} VP")
    }

    "render the final score and winner when the game is over" in {
      val table = new dominion.model.table.PlayTable(
        List((BasicCards.province, 0), (BasicCards.copper, 10))
      )
      val game = new Game(
        Vector(Player(1), Player(2)),
        GameMode.StandardDeck,
        None,
        table
      )
      game.players.head.addCardToHand(BasicCards.estate)
      game.advancePhase()

      val winnerLine = GameView.render(game)
        .linesIterator.find(_.contains("SPIEL BEENDET")).get

      game.isGameOver shouldBe true
      winnerLine should include("Spieler 1")
      winnerLine should include("1 VP")
    }

    "render every winner when the scores are tied" in {
      val table = new dominion.model.table.PlayTable(
        List((BasicCards.province, 0), (BasicCards.copper, 10))
      )
      val game = new Game(
        Vector(Player(1), Player(2)),
        GameMode.StandardDeck,
        None,
        table
      )
      game.players.foreach(_.addCardToHand(BasicCards.estate))
      game.advancePhase()

      val winnerLine = GameView.render(game)
        .linesIterator.find(_.contains("SPIEL BEENDET")).get

      winnerLine should include("Spieler 1")
      winnerLine should include("Spieler 2")
      winnerLine should include("1 VP")
    }
  }
}
