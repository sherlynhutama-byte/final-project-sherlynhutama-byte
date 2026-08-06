package model

import scala.collection.mutable.ListBuffer
import util.StringHelper
import Repository.*

class Inventory(private val foodRepo: FoodRepo):

  private val items = ListBuffer[FoodItem]()

  def getAllItems: List[FoodItem] =
    foodRepo.getAllFood

  def updateQuantity(id: Long, newQuantity: Int): Boolean =
    foodRepo.updateQuantity(id, newQuantity)

  def removeItem(id: Long): Unit =
    foodRepo.removeFood(id)

  def addItem(item: FoodItem): Unit =
    foodRepo.addFood(item)

  def getQuantity(name: String): Int =
    val normalized = StringHelper.normalize(name)
    items.find(_.name.equalsIgnoreCase(normalized))
      .map(_.quantity)
      .getOrElse(0)

  def lowStock(threshold: Int = 10): List[FoodItem] =
    items.filter(_.quantity <= threshold).toList

  def applyDonation(donation: Donation): Unit =
    val existing = foodRepo.findByName(donation.foodName)
  
    existing match
  
      case Some(item) =>
        foodRepo.updateQuantity(
          item.id,
          item.quantity + donation.quantity
        )
  
      case None =>
        foodRepo.addFood(
          FoodItem(
            donation.id,
            donation.foodName,
            donation.quantity
          )
        )