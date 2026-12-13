inThisBuild(List(
  organization := "com.github.mrdimosthenis",
  homepage := Some(url("https://github.com/mrdimosthenis/scala-synapses")),
  licenses := List("MIT" -> url("https://opensource.org/licenses/MIT")),
  developers := List(
    Developer(
      "mrdimosthenis",
      "Dimos Michailidis",
      "mrdimosthenis@hotmail.com",
      url("https://github.com/mrdimosthenis")
    )
  )
))

val scala3Version = "3.3.9"

val latestScala3Version = "3.10.1"

val circeVersion = "0.14.17"

lazy val root = project
  .in(file("."))
  .settings(
    name := "synapses",

    scalaVersion := scala3Version,

    crossScalaVersions := List(scala3Version, latestScala3Version),

    publish / skip := scalaVersion.value != scala3Version,

    libraryDependencies ++= Seq(
      "org.scala-lang.modules" %% "scala-parallel-collections" % "1.3.0",
      "io.circe" %% "circe-core" % circeVersion,
      "io.circe" %% "circe-generic" % circeVersion,
      "io.circe" %% "circe-parser" % circeVersion,
      "com.novocode" % "junit-interface" % "0.11" % Test,
      "junit" % "junit" % "4.13.2" % Test,
      "com.github.tototoshi" %% "scala-csv" % "2.0.0" % Test
    )
  )

lazy val docs = project
  .in(file("synapses-docs"))
  .settings(
    scalaVersion := scala3Version,
    mdocOut := (LocalRootProject / baseDirectory).value,
    publish / skip := true
  )
  .dependsOn(root)
  .enablePlugins(MdocPlugin)
