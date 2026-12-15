val scala3Version = "3.3.9"

val circeVersion = "0.14.17"

lazy val root = project
  .in(file("."))
  .enablePlugins(ScalaJSPlugin)
  .settings(
    name := "synapses",

    scalaVersion := scala3Version,

    scalaJSUseMainModuleInitializer := false,

    libraryDependencies ++= Seq(
      "io.circe" %%% "circe-core" % circeVersion,
      "io.circe" %%% "circe-generic" % circeVersion,
      "io.circe" %%% "circe-parser" % circeVersion
    )
  )
