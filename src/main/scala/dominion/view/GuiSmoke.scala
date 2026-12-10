package dominion.view

// $COVERAGE-OFF$
import scalafx.Includes.*
import scalafx.animation.PauseTransition
import scalafx.application.{JFXApp3, Platform}
import scalafx.scene.Scene
import scalafx.scene.control.Label
import scalafx.scene.layout.StackPane

/**
 * Minimal ScalaFX smoke test. Opens a window, closes it after three seconds.
 *
 * Run with: sbt "runMain dominion.view.runGuiSmoke"
 */
object GuiSmoke extends JFXApp3:

  override def start(): Unit =
    stage = new JFXApp3.PrimaryStage:
      title = "Dominion - ScalaFX Smoke Test"
      width = 360
      height = 120
      scene = new Scene:
        root = new StackPane:
          children = new Label("ScalaFX läuft ✅")

    val closeAfter = new PauseTransition(javafx.util.Duration.seconds(3))
    closeAfter.onFinished = _ => Platform.exit()
    closeAfter.play()

@main def runGuiSmoke(): Unit = GuiSmoke.main(Array.empty)
// $COVERAGE-ON$
