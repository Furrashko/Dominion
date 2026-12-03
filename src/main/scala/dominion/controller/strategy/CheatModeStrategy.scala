package dominion.controller.strategy

class CheatModeStrategy extends MenuStrategy {

  override def execute(): MenuResult = {
    // The actual cheat-mode rules are not implemented yet.
    MenuResult(continue = true, Some("Cheat Mode selected."))
  }
}
