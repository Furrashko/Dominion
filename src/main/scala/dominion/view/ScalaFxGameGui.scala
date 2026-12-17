package dominion.view

// $COVERAGE-OFF$
import dominion.controller.GameCommandControllerApi
import dominion.model.DecisionProvider
import dominion.util.GameGui
import scalafx.application.Platform
import java.util.concurrent.atomic.{AtomicBoolean, AtomicReference}

/** Opens one ScalaFX window per game and keeps the toolkit alive between games. */
final class ScalaFxGameGui(guiThreadDecisions: DecisionProvider) extends GameGui:

  private val view = new AtomicReference[Option[GameGuiView]](None)

  override def open(
    controller: GameCommandControllerApi,
    interactiveDecisions: DecisionProvider
  ): Unit = {
    ScalaFxGameGui.startPlatform()
    controller.setDecisionProvider(new GuiAwareDecisionProvider(interactiveDecisions, guiThreadDecisions))
    val guiView = new GameGuiView(controller)
    view.set(Some(guiView))
    guiView.show()
  }

  override def close(): Unit =
    view.getAndSet(None).foreach(_.close())

object ScalaFxGameGui:

  private val started = new AtomicBoolean(false)

  private def startPlatform(): Unit =
    if (started.compareAndSet(false, true)) {
      Platform.implicitExit = false
      Platform.startup(() => ())
    }

  def shutdown(): Unit =
    if (started.get()) Platform.exit()
// $COVERAGE-ON$
