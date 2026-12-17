package dominion.model.impl.playset

import dominion.model.ActionCard
import dominion.model.playset.PlaySetDefinition

private[model] final class PlaySetDefinitionImpl(
  val name: String,
  val actionCardFactories: Vector[() => ActionCard]
) extends PlaySetDefinition:
  require(name.trim.nonEmpty, "PlaySet name cannot be empty")
  require(actionCardFactories.size == PlaySetDefinition.RequiredActionCardCount,
    s"A PlaySet must contain exactly ${PlaySetDefinition.RequiredActionCardCount} ActionCards")

  private val validationCards = actionCardFactories.map(_())
  private val names = validationCards.map(_.name)

  require(names.distinct.size == names.size,
    "A PlaySet must contain ten differently named ActionCards")

  def createActionCards: Vector[ActionCard] =
    actionCardFactories.map(_())

  def actionCardNames: Vector[String] =
    validationCards.map(_.name)
