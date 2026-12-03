ThisBuild / scalaVersion := "3.9.0"
ThisBuild / organization := "de.furrashko"
ThisBuild / version := "0.1.0-SNAPSHOT"

libraryDependencies += "org.scalactic" %% "scalactic" % "3.2.14"
libraryDependencies += "org.scalatest" %% "scalatest" % "3.2.14" % "test"
libraryDependencies += "org.scalafx" %% "scalafx" % "27.0.0-R39"

// Avoids JavaFX double-initialization issues when running via sbt
fork := true

// Keep the TUI playable with forked runs and avoid the main-class prompt
Compile / run / mainClass := Some("dominion.main")
Compile / run / connectInput := true

lazy val root = (project in file("."))
  .settings(
    name := "Dominion"
  )
