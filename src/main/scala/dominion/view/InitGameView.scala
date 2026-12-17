package dominion.view

import dominion.controller.InitGameControllerApi
import dominion.controller.impl.InitGameEvent
import dominion.util.{ConsoleIO, Observer, PlaySet}

class InitGameView(controller: InitGameControllerApi, console: ConsoleIO) extends Observer[InitGameEvent] {

  controller.addObserver(this)

  override def update(event: InitGameEvent): Unit = event match {
    case InitGameEvent.ShowPlayerCountPrompt =>
      console.println("Number of Players:")
    case InitGameEvent.PlayerCountSelected(count) =>
      console.println(s"Number of Players selected: $count\n")
    case InitGameEvent.ShowPlaySetSelection =>
      console.println("Select Playset:")
    case InitGameEvent.ShowPlaySets(playSets) =>
      showPlaySets(playSets)
    case InitGameEvent.PlaySetSelected(playSet) =>
      console.println(s"Playset selected: ${playSet.displayName}\n")
    case InitGameEvent.InvalidInput(min, max) =>
      console.println(s"Invalid input! Enter an integer between $min and $max.\n")
    case InitGameEvent.InvalidPlaySetInput(validIds) =>
      val allowed = if (validIds.isEmpty) "none" else validIds.mkString(", ")
      console.println(s"Invalid PlaySet. Available PlaySet IDs: $allowed\n")
  }

  private def showPlaySets(playSets: Vector[PlaySet]): Unit =
    if (playSets.isEmpty) console.println("No complete PlaySets are currently available.")
    else playSets.foreach(playSet => console.println(s"${playSet.id}: ${playSet.displayName}"))
}
