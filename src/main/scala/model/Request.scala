package model

case class Request(
                    requestId: Long,
                    requesterName: String,
                    foodName: String,
                    quantity: Int,
                    var reqStatus: String = "Processing"
                  ):

  def completeRequest(): Unit =
    reqStatus = "Completed"