package model

import util.*
import java.time.LocalDate

case class Donation(
 id: Long,
 donorName: String,
 foodName: String,
 quantity: Int,
 date: LocalDate = DateHelper.today()
):
  def normalized: Donation =
    this.copy(
      donorName = StringHelper.normalize(donorName),
      foodName = StringHelper.normalize(foodName)
    )

  def describe: String =
    val d = normalized
    s"Donation ID: ${d.id} | Donor: ${d.donorName} | Food: ${d.foodName} | Quantity: ${d.quantity} | Date: ${d.date}"