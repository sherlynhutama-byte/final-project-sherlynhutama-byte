package util

object StringHelper:
  def normalize(input: String): String =
    input.trim.toLowerCase.capitalize