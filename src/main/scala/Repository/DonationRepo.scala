package Repository

import model.Donation
import scala.collection.mutable.ListBuffer

class DonationRepo:

  private val donations: ListBuffer[Donation] = ListBuffer.empty

  def addDonation(donation: Donation): Unit =
    donations += donation

  def getAllDonations: List[Donation] =
    donations.toList