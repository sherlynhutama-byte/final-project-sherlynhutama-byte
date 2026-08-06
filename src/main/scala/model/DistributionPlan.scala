package model

import util.DateHelper

case class DistributionPlan(
                             planId: Long,
                             date: String,
                             allocItems: List[FoodItem],
                             quantity: Int,
                             var planStatus: String = "Planned"
                           ):

  def completePlan(): Unit =
    planStatus = "Completed"