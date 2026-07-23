package controllers

import play.api.mvc._
import play.api.db.slick.{DatabaseConfigProvider, HasDatabaseConfigProvider}
import slick.jdbc.JdbcProfile
import models._
import actions.CartSessionAction
import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}
import play.api.libs.json._

class OrderController @Inject() (
    protected val dbConfigProvider: DatabaseConfigProvider,
    val controllerComponents:       ControllerComponents,
    cartSessionAction:              CartSessionAction,
)(using ec: ExecutionContext)
    extends BaseController
    with HasDatabaseConfigProvider[JdbcProfile] {

  import profile.api.{DBIO => SlickDBIO, _}

  implicit val orderLineWrites: OWrites[OrderLineView] = Json.writes[OrderLineView]
  implicit val orderViewWrites: OWrites[OrderView] = Json.writes[OrderView]

  // ── Authenticated: show checkout form ──────────────────────────
  def checkoutForm(): Action[AnyContent] = cartSessionAction.async { implicit request =>
    val sid = request.cartSessionId
    loadCartLines(sid).map { lines =>
      if (lines.isEmpty) Redirect(routes.CartController.show())
      else Ok(views.html.order.checkout(lines, CheckoutForm("","","","","","","","","","")))
    }
  }

  // ── Authenticated: submit checkout ─────────────────────────────
  def submit(): Action[AnyContent] = cartSessionAction.async { implicit request =>
    val sid = request.cartSessionId
    request.body.asFormUrlEncoded match {
      case None =>
        Future.successful(BadRequest(Json.obj("error" -> "Expected form data")))
      case Some(formData) =>
        val fields = formData.view.mapValues(_.headOption.getOrElse("")).toMap
        val f = CheckoutForm(
          shippingName    = fields.getOrElse("shippingName", "").trim,
          shippingAddress = fields.getOrElse("shippingAddress", "").trim,
          shippingCity    = fields.getOrElse("shippingCity", "").trim,
          shippingState   = fields.getOrElse("shippingState", "").trim,
          shippingZip     = fields.getOrElse("shippingZip", "").trim,
          billingName     = fields.getOrElse("billingName", "").trim,
          billingAddress  = fields.getOrElse("billingAddress", "").trim,
          billingCity     = fields.getOrElse("billingCity", "").trim,
          billingState    = fields.getOrElse("billingState", "").trim,
          billingZip      = fields.getOrElse("billingZip", "").trim,
        )
        val errors = validateCheckout(f)
        if (errors.nonEmpty) {
          loadCartLines(sid).map { lines =>
            BadRequest(views.html.order.checkout(lines, f, errors))
          }
        } else {
          placeOrder(sid, f).map { orderId =>
            Redirect(routes.OrderController.confirmation(orderId))
          }.recover { case ex: Exception =>
            val errorMap = Map("general" -> s"Could not place order: ${ex.getMessage}")
            InternalServerError(views.html.order.checkout(Seq.empty, f, errorMap))
          }
        }
    }
  }

  // ── Authenticated + authorized: order confirmation ─────────────
  def confirmation(id: Long): Action[AnyContent] = cartSessionAction.async { implicit request =>
    val sid = request.cartSessionId
    loadOwnedOrderView(id, sid).map {
      case Some(orderView) => Ok(views.html.order.confirmation(orderView))
      case None            => NotFound(views.html.main("Order Not Found")(
        views.html.coffee.notFound()
      ))
    }
  }

  // ── Authenticated + authorized: order JSON ─────────────────────
  def orderJson(id: Long): Action[AnyContent] = cartSessionAction.async { implicit request =>
    val sid = request.cartSessionId
    loadOwnedOrderView(id, sid).map {
      case Some(ov) => Ok(Json.toJson(ov))
      case None     => NotFound(Json.obj("error" -> "Order not found"))
    }
  }

  // ── Private helpers ────────────────────────────────────────────

  private def validateCheckout(f: CheckoutForm): Map[String, String] = {
    var errs = Map.empty[String, String]
    if (f.shippingName.isEmpty)    errs += "shippingName"    -> "Name is required"
    if (f.shippingAddress.isEmpty) errs += "shippingAddress" -> "Address is required"
    if (f.shippingCity.isEmpty)    errs += "shippingCity"    -> "City is required"
    if (f.shippingState.isEmpty)   errs += "shippingState"   -> "State is required"
    if (f.shippingZip.isEmpty)     errs += "shippingZip"     -> "ZIP code is required"
    if (f.billingName.isEmpty)     errs += "billingName"     -> "Name is required"
    if (f.billingAddress.isEmpty)  errs += "billingAddress"  -> "Address is required"
    if (f.billingCity.isEmpty)     errs += "billingCity"     -> "City is required"
    if (f.billingState.isEmpty)    errs += "billingState"    -> "State is required"
    if (f.billingZip.isEmpty)      errs += "billingZip"      -> "ZIP code is required"
    errs
  }

  private def placeOrder(sid: String, form: CheckoutForm): Future[Long] = {
    val action = (for {
      cartLines <- loadCartLinesDBIO(sid)
      _         <- if (cartLines.isEmpty) SlickDBIO.failed(new Exception("Cart is empty"))
                   else SlickDBIO.successful(())
      totalCents = cartLines.map(_.lineTotal).sum.toLong
      orderId   <- (Orders.query returning Orders.query.map(_.id)) += Order(
                     0L, form.shippingName, form.shippingAddress, form.shippingCity,
                     form.shippingState, form.shippingZip, form.billingName,
                     form.billingAddress, form.billingCity, form.billingState,
                     form.billingZip, totalCents, "placed",
                     new java.sql.Timestamp(System.currentTimeMillis()), sid)
      _ <- SlickDBIO.sequence(cartLines.map { line =>
             OrderItems.query += OrderItem(0L, orderId, line.coffeeId, line.name,
                                           line.priceCents, line.quantity)
           })
      _ <- CartItems.query.filter(_.cartSessionId === sid).delete
    } yield orderId).transactionally

    db.run(action)
  }

  private def loadCartLinesDBIO(sid: String): SlickDBIO[Seq[CartLine]] = {
    val query = for {
      (ci, c) <- CartItems.query.filter(_.cartSessionId === sid) join Coffees.query on (_.coffeeId === _.id)
    } yield (ci.id, c.id, c.name, c.origin, c.roastType, c.imageUrl, c.priceCents, ci.quantity)

    query.result.map(_.map { row =>
      val qty = row._8
      CartLine(row._1, row._2, row._3, row._4, row._5, row._6, row._7, qty, row._7 * qty)
    })
  }

  private def loadCartLines(sid: String): Future[Seq[CartLine]] =
    db.run(loadCartLinesDBIO(sid))

  /**
   * Loads an order view ONLY if the order belongs to the authenticated session.
   * Returns None for orders owned by other sessions, preventing IDOR enumeration.
   */
  private def loadOwnedOrderView(orderId: Long, sid: String): Future[Option[OrderView]] = {
    val orderQuery = Orders.query.filter(o => o.id === orderId && o.cartSessionId === sid).result.headOption
    val itemsQuery = (for {
      (oi, c) <- OrderItems.query.filter(_.orderId === orderId) join Coffees.query on (_.coffeeId === _.id)
    } yield (oi.productNameSnapshot, oi.priceSnapshotCents, oi.quantity)).result

    db.run(orderQuery zip itemsQuery).map { case (orderOpt, itemRows) =>
      orderOpt.map { order =>
        val items = itemRows.map { row =>
          OrderLineView(row._1, row._2, row._3, row._2 * row._3)
        }
        OrderView(order.id, order.shippingName, order.shippingAddress,
          order.shippingCity, order.shippingState, order.shippingZip,
          order.billingName, order.billingAddress, order.billingCity,
          order.billingState, order.billingZip, order.orderTotalCents,
          order.status, order.createdAt, items)
      }
    }
  }
}
