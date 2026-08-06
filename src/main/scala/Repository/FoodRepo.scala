package Repository

import model.*
import scala.io.Source
import scala.util.{Try, Using}
import scala.collection.mutable.ListBuffer
import java.io.PrintWriter
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import util.*

class FoodRepo:

  private val foods: ListBuffer[FoodItem] = ListBuffer.empty

  private val formatter =
    DateTimeFormatter.ofPattern("dd-MM-yyyy")

  loadFromCsv("food_items.csv")

  def addFood(food: FoodItem): Unit =
    val normalizedName = StringHelper.normalize(food.name)

    val existingIndex =
      foods.indexWhere(_.name.equalsIgnoreCase(normalizedName))
    if existingIndex == -1 then
      foods += food.copy(name = normalizedName)
    else
      val existing = foods(existingIndex)

      foods(existingIndex) =
        existing.copy(
          quantity = existing.quantity + food.quantity
        )
    saveToCsv("food_items.csv")

  def getAllFood: List[FoodItem] =
    foods.toList

  def findByName(name: String): Option[FoodItem] =
    foods.find(_.name.equalsIgnoreCase(name))

  def removeFood(id: Long): Unit =
    foods.filterInPlace(_.id != id)
    saveToCsv("food_items.csv")

  def updateQuantity(id: Long, newQuantity: Int): Boolean =

    val index = foods.indexWhere(_.id == id)

    if index == -1 then
      false
    else
      val old = foods(index)
      foods(index) =
        old.copy(quantity = newQuantity)
      saveToCsv("food_items.csv")
      true


  def loadFromCsv(path: String): Unit =

    Using(Source.fromResource(path.stripPrefix("/"))) { source =>

      val lines = source.getLines().toList

      if lines.nonEmpty then

        val dataLines = lines.tail

        for ((line, index) <- dataLines.zipWithIndex) do
  
          val fields = line.split(",", -1).map(_.trim)

          if fields.length >= 3 then
    
            val idOpt =
              Try(fields(0).toLong).toOption
      
            val name =
              fields(1)
      
            val quantityOpt =
              Try(fields(2).toInt).toOption

            (idOpt, quantityOpt) match

              case (Some(id), Some(quantity)) =>
                foods += FoodItem(
                  id,
                  name,
                  quantity
                )
              case _ =>
                println(
                  s"Skipping invalid row ${index + 2}: $line"
                )
          else
            println(
              s"Skipping malformed row ${index + 2}: $line"
            )
      else
        println("Food CSV is empty")
            }.recover:
      case error =>
        println(
          s"Failed to load food items: ${error.getMessage}"
        )

  def saveToCsv(path: String): Unit =
    val writer = new PrintWriter(
      new java.io.File("src/main/resources/" + path)
    )

    try
      writer.println("id,name,quantity")
      foods.foreach(food =>
        writer.println(
          s"${food.id},${food.name},${food.quantity}"
        )
      )

    finally
      writer.close()