package Repository

import model.*
import scala.io.Source
import scala.util.{Try, Using}
import scala.collection.mutable.ListBuffer
import java.io.PrintWriter

class DistributionPlanRepo:

  private val plans = ListBuffer[DistributionPlan]()

  loadFromCsv("plans.csv")


  def addPlan(plan: DistributionPlan): Unit =
    plans += plan
    saveToCsv("plans.csv")


  def getAllPlans: List[DistributionPlan] =
    plans.toList


  def removePlan(planId: Long): Unit =
    plans.filterInPlace(_.planId != planId)
    saveToCsv("plans.csv")


  def loadFromCsv(path: String): Unit =

    Using(Source.fromResource(path.stripPrefix("/"))) { source =>

      val lines = source.getLines().toList

      if lines.nonEmpty then

        lines.tail.foreach { line =>

          val fields = line.split(",", -1)

          if fields.length >= 5 then

            plans += DistributionPlan(
              fields(0).toLong,
              fields(1),
              List(
                FoodItem(
                  fields(2).toLong,
                  fields(3),
                  fields(4).toInt
                )
              ),
              fields(4).toInt,
              "Planned"
            )

        }

    }.recover:
      case e =>
        println(s"Failed loading plans: ${e.getMessage}")


  def saveToCsv(path: String): Unit =

    val writer =
      new PrintWriter(
        new java.io.File("src/main/resources/" + path)
      )

    try

      writer.println("planId,date,foodId,foodName,quantity")

      plans.foreach(plan =>

        val food = plan.allocItems.head

        writer.println(
          s"${plan.planId},${plan.date},${food.id},${food.name},${plan.quantity}"
        )

      )

    finally
      writer.close()