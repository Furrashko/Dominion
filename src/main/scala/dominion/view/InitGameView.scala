package dominion.view

import dominion.controller.{InitGameController, InitGameEvent}
import dominion.model.playset.PlaySetCatalog
import dominion.util.Observer

class InitGameView(controller: InitGameController) extends Observer[InitGameEvent] {

  controller.addObserver(this)

  override def update(event: InitGameEvent): Unit = event match {
    case InitGameEvent.ShowPlayerCountPrompt =>
      println("Number of Players:")
    case InitGameEvent.PlayerCountSelected(count) =>
      println(s"Number of Players selected: $count\n")
    case InitGameEvent.ShowPlaySetSelection =>
      println("Select Playset:")
    case InitGameEvent.ShowPlaySets =>
      showPlaySets()
    case InitGameEvent.PlaySetSelected(playSet) =>
      println(s"Playset selected: ${playSet.displayName}\n")
    case InitGameEvent.InvalidInput(min, max) =>
      println(s"Invalid input! Enter an integer between $min and $max.\n")
    case InitGameEvent.InvalidPlaySetInput(validIds) =>
      val allowed = if (validIds.isEmpty) "none" else validIds.mkString(", ")
      println(s"Invalid PlaySet. Available PlaySet IDs: $allowed\n")
  }

  private def showPlaySets(): Unit = {
    val available = PlaySetCatalog.availablePlaySets
    if (available.isEmpty) println("No complete PlaySets are currently available.")
    else available.foreach(playSet => println(s"${playSet.id}: ${playSet.displayName}"))
  }
}
