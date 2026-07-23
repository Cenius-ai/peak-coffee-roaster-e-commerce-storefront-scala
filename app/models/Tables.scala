package models

import slick.jdbc.H2Profile.api._
import java.sql.Timestamp

// ---- Slick table definitions ----

class Coffees(tag: Tag) extends Table[Coffee](tag, "coffees") {
  def id            = column[Long]("id", O.PrimaryKey, O.AutoInc)
  def name          = column[String]("name")
  def description   = column[String]("description")
  def origin        = column[String]("origin")
  def roastType     = column[String]("roast_type")
  def priceCents    = column[Int]("price_cents")
  def imageUrl      = column[String]("image_url")
  def stockQuantity = column[Int]("stock_quantity")
  def createdAt     = column[Timestamp]("created_at")

  def * = (id, name, description, origin, roastType, priceCents, imageUrl, stockQuantity, createdAt)
    .mapTo[Coffee]
}

object Coffees {
  val query = TableQuery[Coffees]
}

class CartItems(tag: Tag) extends Table[CartItem](tag, "cart_items") {
  def id            = column[Long]("id", O.PrimaryKey, O.AutoInc)
  def cartSessionId = column[String]("cart_session_id")
  def coffeeId      = column[Long]("coffee_id")
  def quantity      = column[Int]("quantity")

  def coffee = foreignKey("fk_cart_coffee", coffeeId, Coffees.query)(_.id, onDelete = ForeignKeyAction.Cascade)

  def * = (id, cartSessionId, coffeeId, quantity).mapTo[CartItem]
}

object CartItems {
  val query = TableQuery[CartItems]
}

class Orders(tag: Tag) extends Table[Order](tag, "orders") {
  def id              = column[Long]("id", O.PrimaryKey, O.AutoInc)
  def shippingName    = column[String]("shipping_name")
  def shippingAddress = column[String]("shipping_address")
  def shippingCity    = column[String]("shipping_city")
  def shippingState   = column[String]("shipping_state")
  def shippingZip     = column[String]("shipping_zip")
  def billingName     = column[String]("billing_name")
  def billingAddress  = column[String]("billing_address")
  def billingCity     = column[String]("billing_city")
  def billingState    = column[String]("billing_state")
  def billingZip      = column[String]("billing_zip")
  def orderTotalCents = column[Long]("order_total_cents")
  def status          = column[String]("status")
  def createdAt       = column[Timestamp]("created_at")
  def cartSessionId   = column[String]("cart_session_id")

  def * = (id, shippingName, shippingAddress, shippingCity, shippingState, shippingZip,
           billingName, billingAddress, billingCity, billingState, billingZip,
           orderTotalCents, status, createdAt, cartSessionId).mapTo[Order]
}

object Orders {
  val query = TableQuery[Orders]
}

class OrderItems(tag: Tag) extends Table[OrderItem](tag, "order_items") {
  def id                  = column[Long]("id", O.PrimaryKey, O.AutoInc)
  def orderId             = column[Long]("order_id")
  def coffeeId            = column[Long]("coffee_id")
  def productNameSnapshot = column[String]("product_name_snapshot")
  def priceSnapshotCents  = column[Int]("price_snapshot_cents")
  def quantity            = column[Int]("quantity")

  def order  = foreignKey("fk_oi_order", orderId, Orders.query)(_.id, onDelete = ForeignKeyAction.Cascade)
  def coffee = foreignKey("fk_oi_coffee", coffeeId, Coffees.query)(_.id, onDelete = ForeignKeyAction.SetNull)

  def * = (id, orderId, coffeeId, productNameSnapshot, priceSnapshotCents, quantity).mapTo[OrderItem]
}

object OrderItems {
  val query = TableQuery[OrderItems]
}
