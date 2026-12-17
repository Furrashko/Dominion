package dominion.model.impl.playset.presets

import dominion.model.playset.PlaySetDefinition
import dominion.model.impl.actioncard.*

object FirstGame:
  val definition: PlaySetDefinition =
    PlaySetDefinition.custom(
      name = "First Game",
      actionCardFactories = Vector(
        () => new Cellar,
        () => new Market,
        () => new Militia,
        () => new Mine,
        () => new Moat,
        () => new Remodel,
        () => new Smithy,
        () => new Village,
        () => new Workshop,
        () => new Woodcutter
      )
    )
