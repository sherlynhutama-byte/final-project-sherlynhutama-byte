scalaVersion := "3.3.8"

lazy val root = rootProject
  .settings(
    name := "Final Project",
    libraryDependencies ++= Seq(
      "org.scalafx" %% "scalafx" % "21.0.0-R31"
    )
  )
