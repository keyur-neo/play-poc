name := """practice-crud"""
organization := "com.play.poc"

version := "1.0-SNAPSHOT"

lazy val root = (project in file(".")).enablePlugins(PlayJava)

scalaVersion := "2.13.17"

libraryDependencies ++= Seq(
  guice,
  "io.r2dbc" % "r2dbc-h2" % "1.0.0.RELEASE",
  "io.r2dbc" % "r2dbc-pool" % "1.0.0.RELEASE",
  "io.projectreactor" % "reactor-core" % "3.6.0",
  "com.fasterxml.jackson.core" % "jackson-databind" % "2.14.3",
  "org.springframework.data" % "spring-data-r2dbc" % "3.4.4"
)
