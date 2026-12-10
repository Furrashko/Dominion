package dominion.controller

/** Command-oriented API used by text-command clients such as the TUI and GUI. */
trait GameCommandControllerApi extends GameControllerApi:

  def execute(command: String): Boolean
  def showInitialState(): Unit
  def showPrompt(): Unit
