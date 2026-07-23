package controllers

import play.api.mvc._
import play.api.db.slick.{DatabaseConfigProvider, HasDatabaseConfigProvider}
import slick.jdbc.JdbcProfile
import models._
import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}
import play.api.libs.json._
import java.util.UUID

class CartController @Inject() (
    protected val dbConfigProvider: DatabaseConfigProvider,
    val controllerComponents:       ControllerComponents,
)(using ec: ExecutionContext)
    extends BaseController
    with HasDatabaseConfigProvider[JdbcProfile] {

  // Import Slick API — use PlaySession alias to avoid shadowing play.api.mvc.Session
  import profile.api.{DBIO => SlickDBIO, _}
  import play.api.mvc.{Session => PlaySession}

  implicit val cartLineWrites: OWrites[CartLine] = Json.writes[CartLine]
  implicit val cartSummaryWrites: OWrites[CartSummary] = Json.writes[CartSummary]

  private val CART_SESSION_KEY = "cartSessionId"

  private def getOrCreateCartId(request: Request[_]): (String, PlaySession) = {
    request.session.get(CART_SESSION_KEY) match {
      case Some(sid) => (sid, request.session)
      case None =>
        val sid = UUID.randomUUID().toString
        (sid, request.session + (CART_SESSION_KEY -> sid))
    }
  }

  // --- Server-rendered cart page ---
  def show(): Action[AnyContent] = Action.async { implicit request =>
    val (sid, session) = getOrCreateCartId(request)
    loadCartLines(sid).map { lines =>
      Ok(views.html.cart.show(lines)).withSession(session)
    }
  }

  // --- JSON API: get cart ---
  def getCart(): Action[AnyContent] = Action.async { implicit request =>
    val (sid, session) = getOrCreateCartId(request)
    loadCartSummary(sid).map { summary =>
      Ok(Json.toJson(summary)).withSession(session)
    }
  }

  // --- JSON API: add to cart ---
  def add(): Action[AnyContent] = Action.async { implicit request =>
    val (sid, session) = getOrCreateCartId(request)

    val jsonOpt = for {
      body     <- request.body.asJson
      coffeeId <- (body \ "coffeeId").asOpt[Long]
      quantity <- (body \ "quantity").asOpt[Int]
    } yield (coffeeId, quantity.max(1))

    jsonOpt match {
      case None =>
        Future.successful(BadRequest(Json.obj("error" -> "Invalid request: need coffeeId and quantity")))
      case Some((coffeeId, quantity)) =>
        val action: SlickDBIO[Either[Result, Unit]] = (for {
          coffeeOpt <- Coffees.query.filter(_.id === coffeeId).result.headOption
          result <- coffeeOpt match {
            case None =>
              SlickDBIO.successful(Left(NotFound(Json.obj("error" -> "Coffee not found"))))
            case Some(_) =>
              val existing = CartItems.query.filter(ci => ci.cartSessionId === sid && ci.coffeeId === coffeeId)
              for {
                items <- existing.result
                _ <- if (items.nonEmpty)
                       existing.map(_.quantity).update(items.head.quantity + quantity)
                     else
                       (CartItems.query += CartItem(0L, sid, coffeeId, quantity))
              } yield Right(())
          }
        } yield result).transactionally

        db.run(action).flatMap {
          case Left(errorResult) => Future.successful(errorResult)
          case Right(_) =>
            loadCartSummaryAction(sid).map { summary =>
              Ok(Json.toJson(summary)).withSession(session)
            }
        }
    }
  }

  // --- JSON API: update cart item quantity ---
  def update(): Action[AnyContent] = Action.async { implicit request =>
    val (sid, session) = getOrCreateCartId(request)

    val jsonOpt = for {
      body       <- request.body.asJson
      cartItemId <- (body \ "cartItemId").asOpt[Long]
      quantity   <- (body \ "quantity").asOpt[Int]
    } yield (cartItemId, quantity)

    jsonOpt match {
      case None =>
        Future.successful(BadRequest(Json.obj("error" -> "Invalid request: need cartItemId and quantity")))
      case Some((cartItemId, quantity)) if quantity < 1 =>
        db.run(CartItems.query.filter(ci => ci.id === cartItemId && ci.cartSessionId === sid).delete)
          .flatMap(_ => cartSummaryResponse(sid, session))
      case Some((cartItemId, quantity)) =>
        db.run(CartItems.query.filter(ci => ci.id === cartItemId && ci.cartSessionId === sid)
          .map(_.quantity).update(quantity))
          .flatMap(_ => cartSummaryResponse(sid, session))
    }
  }

  // --- JSON API: remove from cart ---
  def remove(id: Long): Action[AnyContent] = Action.async { implicit request =>
    val (sid, session) = getOrCreateCartId(request)
    db.run(CartItems.query.filter(ci => ci.id === id && ci.cartSessionId === sid).delete)
      .flatMap(_ => cartSummaryResponse(sid, session))
  }

  // --- Internal helpers ---

  private def cartSummaryResponse(sid: String, session: PlaySession): Future[Result] =
    loadCartSummary(sid).map(s => Ok(Json.toJson(s)).withSession(session))

  private def loadCartLines(sid: String): Future[Seq[CartLine]] = {
    val query = for {
      (ci, c) <- CartItems.query.filter(_.cartSessionId === sid) join Coffees.query on (_.coffeeId === _.id)
    } yield (ci.id, c.id, c.name, c.origin, c.roastType, c.imageUrl, c.priceCents, ci.quantity)

    db.run(query.result).map(_.map { row =>
      val qty = row._8
      CartLine(
        cartItemId = row._1, coffeeId = row._2, name = row._3,
        origin = row._4, roastType = row._5, imageUrl = row._6,
        priceCents = row._7, quantity = qty, lineTotal = row._7 * qty,
      )
    })
  }

  private def loadCartSummary(sid: String): Future[CartSummary] =
    loadCartLines(sid).map { lines =>
      CartSummary(
        lines      = lines,
        totalItems = lines.map(_.quantity).sum,
        subtotal   = lines.map(_.lineTotal).sum,
      )
    }

  private def loadCartSummaryAction(sid: String): Future[CartSummary] =
    loadCartSummary(sid)
}
