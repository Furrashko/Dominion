package dominion.controller.strategy

class ExitStrategy extends MenuStrategy {

  override def execute(): MenuResult =
    MenuResult(continue = false, Some("Exiting Dominion..."))
}
