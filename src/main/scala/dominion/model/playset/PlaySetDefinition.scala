package dominion.model.playset

import dominion.model.ActionCard
import dominion.model.impl.playset.PlaySetDefinitionImpl

/** Public contract for a validated supply preset. */
trait PlaySetDefinition:
  def name: String
  def actionCardFactories: Vector[() => ActionCard]
  def createActionCards: Vector[ActionCard]
  def actionCardNames: Vector[String]

object PlaySetDefinition:
  val RequiredActionCardCount: Int = 10

  def custom(
    name: String,
    actionCardFactories: Seq[() => ActionCard]
  ): PlaySetDefinition =
    new PlaySetDefinitionImpl(name, actionCardFactories.toVector)
