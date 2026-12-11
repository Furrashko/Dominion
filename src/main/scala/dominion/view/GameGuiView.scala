package dominion.view

// $COVERAGE-OFF$
import javafx.event.ActionEvent
import dominion.controller.GameCommandControllerApi
import dominion.controller.impl.GameControllerEvent
import dominion.model.*
import dominion.util.Observer
import scalafx.Includes.*
import scalafx.application.Platform
import scalafx.scene.Scene
import scalafx.scene.control.{Button, Label, TextArea, TextField}
import scalafx.scene.layout.{BorderPane, HBox, VBox}
import scalafx.stage.Stage
import java.util.concurrent.CountDownLatch
import java.util.concurrent.atomic.{AtomicBoolean, AtomicReference}

/**
 * ScalaFX observer for the game. It sends commands through the same
 * GameController as the TUI and marshals every update onto the FX thread.
 */
final class GameGuiView(controller: GameCommandControllerApi)
    extends Observer[GameControllerEvent]:

  controller.addObserver(this)

  private val stageRef = new AtomicReference[Option[Stage]](None)
  private val outputRef = new AtomicReference[Option[TextArea]](None)
  private val promptRef = new AtomicReference[Option[Label]](None)
  private val closed = new AtomicBoolean(false)

  def show(): Unit = {
    val ready = new CountDownLatch(1)
    Platform.runLater {
      try {
        if (!closed.get() && stageRef.get().isEmpty) {
          val output = new TextArea:
            editable = false
            wrapText = true
          val prompt = new Label("")
          val commandField = new TextField:
            promptText = "Befehl eingeben..."
          val sendButton = new Button("Senden")
          val statusButton = new Button("Status")
          val helpButton = new Button("Hilfe")
          val phaseButton = new Button("Phase")
          val undoButton = new Button("Undo")
          val redoButton = new Button("Redo")
          val quitButton = new Button("Beenden")

          def executeCommand(command: String): Unit = {
            val shouldContinue = controller.execute(command)
            commandField.text = ""
            if (!shouldContinue) close()
          }

          sendButton.onAction = _ => executeCommand(commandField.text.value)
          commandField.onAction = _ => executeCommand(commandField.text.value)
          statusButton.onAction = _ => executeCommand("status")
          helpButton.onAction = _ => executeCommand("help")
          phaseButton.onAction = _ => executeCommand("phase")
          undoButton.onAction = _ => executeCommand("undo")
          redoButton.onAction = _ => executeCommand("redo")
          quitButton.onAction = _ => executeCommand("quit")

          val commandRow = new HBox:
            spacing = 8
            children = Seq(commandField, sendButton)
          val buttonRow = new HBox:
            spacing = 8
            children = Seq(
              statusButton,
              helpButton,
              phaseButton,
              undoButton,
              redoButton,
              quitButton
            )
          val controls = new VBox:
            spacing = 8
            children = Seq(prompt, commandRow, buttonRow)
          val root = new BorderPane:
            center = output
            bottom = controls
          val stage = new Stage:
            title = "Dominion"
            scene = new Scene(root, 900, 700)
            onCloseRequest = _ => executeCommand("quit")

          stageRef.set(Some(stage))
          outputRef.set(Some(output))
          promptRef.set(Some(prompt))
          stage.show()
        }
      } finally {
        ready.countDown()
      }
    }
    ready.await()
  }

  override def update(event: GameControllerEvent): Unit =
    Platform.runLater {
      if (!closed.get()) {
        event match {
          case GameControllerEvent.ShowInitialState =>
            setOutput(
              GameView.sessionInfo(controller.game) + "\n" +
                GameView.helpText + "\n" +
                GameView.render(controller.game)
            )

          case GameControllerEvent.ShowGame =>
            setOutput(GameView.render(controller.game))

          case GameControllerEvent.ShowHelp =>
            appendOutput(GameView.helpText)

          case GameControllerEvent.ShowPrompt(message) =>
            promptRef.get().foreach(_.text = message)

          case GameControllerEvent.ShowMessage(message) =>
            appendOutput(message)

          case GameControllerEvent.GameChanged(_: GameUpdated) =>
            setOutput(GameView.render(controller.game))

          case GameControllerEvent.GameChanged(GameStateRestored) => ()

          case GameControllerEvent.GameChanged(_) => ()
        }
      }
    }

  def close(): Unit =
    if (closed.compareAndSet(false, true)) {
      controller.removeObserver(this)
      Platform.runLater {
        outputRef.set(None)
        promptRef.set(None)
        stageRef.getAndSet(None).foreach(_.close())
      }
    }

  private def setOutput(text: String): Unit =
    outputRef.get().foreach { output =>
      output.text = text
      output.scrollTop = 0
    }

  private def appendOutput(text: String): Unit =
    outputRef.get().foreach { output =>
      val current = output.text.value
      val separator = if (current.isEmpty) "" else "\n"
      output.text = current + separator + text
      output.scrollTop = Double.MaxValue
    }
// $COVERAGE-ON$
