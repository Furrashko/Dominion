package dominion.controller

import dominion.controller.impl.GameLauncher
import dominion.model.*
import dominion.util.PlaySet
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class GameLauncherSpec extends AnyWordSpec with Matchers {

  "GameLauncher.noop" should {

    "accept a game without starting anything" in {
      noException should be thrownBy {
        GameLauncher.noop.launch(
          new Game(
            Vector(Player(1), Player(2)),
            GameMode.StandardDeck,
            Some(PlaySet.FirstGame)
          )
        )
      }
    }
  }
}
