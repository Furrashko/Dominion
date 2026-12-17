package dominion.model

import dominion.model.impl.BaseActionCard

import dominion.model.impl.{Game, PlayerImpl}
import dominion.util.{CollectingObserver, CountingObserver, Observable, PlaySet}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class GameObserverSpec extends AnyWordSpec with Matchers {
  private def createGame(): Game =
    new Game(Vector(new PlayerImpl(1), new PlayerImpl(2)), GameMode.StandardDeck, Some(PlaySet.FirstGame))

  "Game observers" should {
    "be notified when the current player changes" in {
      val game = createGame()
      val observer = new CollectingObserver[GameEvent]
      game.addObserver(observer)
      game.nextTurn()

      // Phase transition and GameUpdated notifications remain part of nextTurn's event contract.
      observer.events.collectFirst {
        case CurrentPlayerChanged(player) => player
      } shouldBe Some(game.players(1))
    }

    "be notified when the phase changes" in {
      val game = createGame()
      val observer = new CollectingObserver[GameEvent]
      game.addObserver(observer)
      game.advancePhase()
      observer.events shouldBe Vector(
        TurnPhaseChanged(game.currentPlayer, TurnPhase.Buy),
        GameUpdated("advance-phase")
      )
    }

    "notify multiple observers" in {
      val game = createGame()
      val first = new CountingObserver[GameEvent]
      val second = new CountingObserver[GameEvent]
      game.addObserver(first)
      game.addObserver(second)
      game.advancePhase()
      first.count shouldBe 2
      second.count shouldBe 2
    }

    "not register the same observer more than once" in {
      val game = createGame()
      val observer = new CountingObserver[GameEvent]
      game.addObserver(observer)
      game.addObserver(observer)
      game.advancePhase()
      observer.count shouldBe 2
    }

    "stop notifying an observer after it is removed" in {
      val game = createGame()
      val observer = new CountingObserver[GameEvent]
      game.addObserver(observer)
      game.removeObserver(observer)
      game.advancePhase()
      observer.count shouldBe 0
    }

    "allow removing an observer multiple times" in {
      val game = createGame()
      val observer = new CountingObserver[GameEvent]
      game.addObserver(observer)
      game.removeObserver(observer)
      game.removeObserver(observer)
      game.advancePhase()
      observer.count shouldBe 0
    }

    "allow registering an observer again after removal" in {
      val game = createGame()
      val observer = new CountingObserver[GameEvent]
      game.addObserver(observer)
      game.removeObserver(observer)
      game.addObserver(observer)
      game.advancePhase()
      observer.count shouldBe 2
    }

    "not notify observers when an operation fails" in {
      val game = createGame()
      val observer = new CollectingObserver[GameEvent]
      game.addObserver(observer)
      intercept[IllegalArgumentException] {
        game.playAction(new BaseActionCard("Foreign", 0) {}, DecisionProvider.default)
      }
      observer.events shouldBe empty
    }
  }

  "Observable" should {
    "support independent observer registrations" in {
      class TestObservable extends Observable[String] {
        def publish(value: String): Unit = notifyObservers(value)
      }
      val observable = new TestObservable
      val firstObserver = new CollectingObserver[String]
      val secondObserver = new CollectingObserver[String]
      observable.addObserver(firstObserver)
      observable.addObserver(secondObserver)
      observable.publish("test")
      firstObserver.events shouldBe Vector("test")
      secondObserver.events shouldBe Vector("test")
    }
  }
}
