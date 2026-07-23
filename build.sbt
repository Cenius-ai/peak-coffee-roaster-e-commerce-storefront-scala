import sbt._
import Keys._

name := "peak-coffee"
version := "1.0.0"
scalaVersion := "3.3.4"

lazy val root = (project in file("."))
  .enablePlugins(PlayScala)
  .settings(
    libraryDependencies ++= Seq(
      guice,
      jdbc,
      evolutions,
      "org.playframework"  %% "play-slick"            % "6.1.1",
      "com.typesafe.slick" %% "slick"                  % "3.5.2",
      "com.typesafe.slick" %% "slick-hikaricp"         % "3.5.2",
      "com.h2database"      % "h2"                     % "2.3.232",
      "org.webjars"         % "bootstrap"              % "5.3.3",
    ),
    scalacOptions ++= Seq(
      "-feature",
    ),
    // Ensure Twirl templates compile
    TwirlKeys.templateImports ++= Seq(
      "controllers._",
      "models._",
    ),
    // Disable doc generation to speed compile
    Compile / doc / sources := Seq.empty,
  )
