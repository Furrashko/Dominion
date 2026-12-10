package dominion.controller.strategy

final case class MenuResult(
  continue: Boolean,
  message: Option[String] = None
)

/**
 * A menu strategy performs one menu action.
 *
 * The controller decides how messages are presented, so strategies never
 * write to the console directly.
 */
trait MenuStrategy:
  def execute(): MenuResult
