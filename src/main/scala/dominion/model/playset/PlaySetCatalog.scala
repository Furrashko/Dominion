package dominion.model.playset

import dominion.model.ActionCard
import dominion.util.PlaySet

/** Public API for querying the built-in and custom play-set definitions. */
object PlaySetCatalog:
  def definition(playSet: PlaySet): PlaySetDefinition =
    dominion.model.impl.playset.PlaySetCatalog.definition(playSet)

  def availablePlaySets: Vector[PlaySet] =
    dominion.model.impl.playset.PlaySetCatalog.availablePlaySets

  def customDefinition(
    name: String,
    actionCards: Seq[() => ActionCard]
  ): PlaySetDefinition =
    PlaySetDefinition.custom(name, actionCards)
