package dominion.model

import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class TurnPhaseSpec extends AnyWordSpec with Matchers {

  "TurnPhase" should {

    "contain the Action phase" in {
      TurnPhase.values.contains(TurnPhase.Action).shouldBe(true)
    }

    "contain the Buy phase" in {
      TurnPhase.values.contains(TurnPhase.Buy).shouldBe(true)
    }

    "contain the Cleanup phase" in {
      TurnPhase.values.contains(TurnPhase.Cleanup).shouldBe(true)
    }

    "expose the phases in turn order" in {
      TurnPhase.values.toVector.shouldBe(
        Vector(TurnPhase.Action, TurnPhase.Buy, TurnPhase.Cleanup)
      )
    }
  }
}
