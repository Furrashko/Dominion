package dominion.controller.strategy

class CheatModeStrategy extends MenuStrategy {

  override def execute(): Boolean = {
    // The actual cheat-mode rules are not implemented yet.
    println("Cheat Mode selected.")
    true
  }
}
