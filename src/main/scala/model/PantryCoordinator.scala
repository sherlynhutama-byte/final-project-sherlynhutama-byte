package model

import Repository.DonationRepo

//ai-assisted #1
//why: efficiency
case class PantryCoordinator(
  override val id: Long,
  override val name: String,
  override val password: String,
  pantryId: Long
) extends User(id, name, password):

  override def role: String = "Coordinator"

  override def describe: String =
    s"[Coordinator] ID: $id, Name: $name"

  def logDonation(
   donationRepo: DonationRepo,
   donorName: String,
   foodName: String,
   quantity: Int
 ): Unit =
    donationRepo.addDonation(
      Donation(
        System.currentTimeMillis(),
        donorName,
        foodName,
        quantity
      )
    )