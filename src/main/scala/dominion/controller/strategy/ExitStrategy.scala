package dominion.controller.strategy

class ExitStrategy extends MenuStrategy {

  override def execute(): Boolean = {
    println("Exiting Dominion...")
    false
  }
}
