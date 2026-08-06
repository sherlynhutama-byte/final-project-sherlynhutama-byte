package Repository

import scala.io.Source
import scala.util.{Try, Using}
import scala.collection.mutable.ListBuffer
import model.*

class UserRepo:

  private val users: ListBuffer[User] = ListBuffer.empty
  
  loadFromCsv("users.csv")
  
  def addUser(user: User): Unit =
    users += user
  
  def allUsers: List[User] =
    users.toList
  
  def loadFromCsv(path: String): Unit =
    Using(Source.fromResource(path.stripPrefix("/"))) { source =>

      val lines = source.getLines().toList

      if lines.nonEmpty then
        val dataLines = lines.tail
  
        for ((line, index) <- dataLines.zipWithIndex) do
          val fields = line.split(",", -1).map(_.trim)
  
          if fields.length >= 5 then
            val idOpt = Try(fields(0).toLong).toOption
            val name = fields(1)
            val password = fields(2)
            val role = fields(3).toLowerCase
            val pantryIdOpt = Try(fields(4).toLong).toOption
  
            (idOpt, pantryIdOpt, role) match
            case (Some(id), Some(pantryId), "coordinator") =>
              users += PantryCoordinator(
                id,
                name,
                password,
                pantryId
              )
  
            case (Some(id), Some(_), "requester") =>
              users += Requester(
                id,
                name,
                password
              )
            case _ =>
              println(s"Skipping invalid row ${index + 2}: $line")
    
          else
            println(s"Skipping malformed row ${index + 2}: $line")
    
      else
        println("Users CSV is empty")
    
    }.recover:
      case error =>
      println(s"Failed to load users: ${error.getMessage}")