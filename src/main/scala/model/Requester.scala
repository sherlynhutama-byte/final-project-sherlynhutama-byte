package model

//ai-assisted #1
//why: efficiency
case class Requester(
  override val id: Long,
  override val name: String,
  override val password: String
) extends User(id, name, password):

  override def role: String = "Requester"

  override def describe: String =
    s"[Requester] ID: $id, Name: $name"