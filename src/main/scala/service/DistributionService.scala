package service

import model.*
import util.DateHelper

object DistributionService:

  def createPlan(
                  planId: Long,
                  items: List[FoodItem],
                  quantity: Int,
                  inventory: Inventory
                ): Option[DistributionPlan] =

    val totalQuantity = items.map(_.quantity).sum

    if totalQuantity >= quantity then
      Some(
        DistributionPlan(
          planId,
          DateHelper.formattedToday(),
          items,
          quantity
        )
      )
    else
      None