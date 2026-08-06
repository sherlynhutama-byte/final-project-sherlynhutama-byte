package model

//ai-assisted #1
//why: efficiency

abstract class User(
 val id: Long,
 val name: String,
 val password: String
):
  def role: String
  def describe: String