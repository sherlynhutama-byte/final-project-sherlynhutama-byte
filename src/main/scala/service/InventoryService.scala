package service

import model.*
import util.*

// ai-assisted: #3
// why: it was already coded as the expiry check, but i realized it did not really make sense in the system so i changed it to stockcheck
// i used ai so that the change is faster.

class InventoryService extends Logger:

  def checkLowStock(items: List[FoodItem]): Unit =

    items.foreach { item =>

      if item.quantity <= 5 then
        log(s"${item.name} is low on stock! Remaining: ${item.quantity}")
    }