package Repository

import model.*
import scala.io.Source
import scala.util.{Try, Using}
import scala.collection.mutable.ListBuffer
import java.io.PrintWriter

class RequestRepo:

  private val requests = ListBuffer.empty[Request]

  loadFromCsv("requests.csv")

  def addRequest(request: Request): Unit =
    requests += request
    saveToCsv("requests.csv")

  def getAllRequests: List[Request] =
    requests.toList

  def completeRequest(requestId: Long): Boolean =
    requests.find(_.requestId == requestId) match
      case Some(request) =>
        requests -= request
        saveToCsv("requests.csv")
        true
      case None =>
        false

  def loadFromCsv(path: String): Unit =

    Using(Source.fromResource(path.stripPrefix("/"))) { source =>
      val lines = source.getLines().toList
      if lines.nonEmpty then
        val dataLines = lines.tail
        for line <- dataLines do
          val fields = line.split(",", -1).map(_.trim)
          if fields.length >= 5 then
            val requestId = fields(0).toLong
            val requesterName = fields(1)
            val foodName = fields(2)
            val quantity = fields(3).toInt
            val status = fields(4)
            requests += Request(
              requestId,
              requesterName,
              foodName,
              quantity,
              status
            )
      else
        println("Request CSV is empty")
    }.recover:
      case error =>
        println(s"Failed to load requests: ${error.getMessage}")

  def saveToCsv(path: String): Unit =
    val writer = new PrintWriter(
      new java.io.File("src/main/resources/" + path)
    )

    try
      writer.println("requestId,requesterName,foodName,quantity,status")

      requests.foreach(request =>
        writer.println(
          s"${request.requestId},${request.requesterName},${request.foodName},${request.quantity},${request.reqStatus}"
        )
      )

    finally
      writer.close()