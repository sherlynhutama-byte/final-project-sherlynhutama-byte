package util

import util.DateHelper

trait Logger:

  private var logs: List[String] = List()

  def log(message: String): Unit =
    val timestamp = DateHelper.formattedToday()
    logs = logs :+ s"[$timestamp] $message"

  def getLogs: List[String] =
    logs

  def clearLogs(): Unit =
    logs = List()