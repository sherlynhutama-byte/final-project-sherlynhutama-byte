package util

import java.time.LocalDate
import java.time.format.DateTimeFormatter

object DateHelper:

  private val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

  def today(): LocalDate =
    LocalDate.now()

  def formattedToday(): String =
  today().format(formatter)