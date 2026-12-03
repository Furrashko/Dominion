package dominion.controller.strategy

class HelpStrategy extends MenuStrategy {

  override def execute(): MenuResult =
    MenuResult(continue = true, Some("print help... feature coming soon™"))
}
