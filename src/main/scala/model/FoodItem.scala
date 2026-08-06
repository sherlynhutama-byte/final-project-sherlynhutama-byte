package model

case class FoodItem(
  id: Long,
  name: String,
  var quantity: Int,
):
  
  def describe: String =
    s"FoodItem($id, $name, quantity=$quantity)"