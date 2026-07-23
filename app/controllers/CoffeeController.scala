package controllers

import play.api.mvc._
import play.api.db.slick.{DatabaseConfigProvider, HasDatabaseConfigProvider}
import slick.jdbc.JdbcProfile
import models._
import javax.inject.Inject
import scala.concurrent.ExecutionContext
import play.api.libs.json._

class CoffeeController @Inject() (
    protected val dbConfigProvider: DatabaseConfigProvider,
    val controllerComponents:       ControllerComponents,
)(using ec: ExecutionContext)
    extends BaseController
    with HasDatabaseConfigProvider[JdbcProfile] {

  import profile.api._

  implicit val coffeeWrites: OWrites[Coffee] = Json.writes[Coffee]

  // --- Server-rendered product detail ---
  def show(id: Long): Action[AnyContent] = Action.async { implicit request =>
    db.run(Coffees.query.filter(_.id === id).result.headOption).map {
      case Some(coffee) => Ok(views.html.coffee.show(coffee))
      case None         => NotFound(views.html.main("Not Found")(
        views.html.coffee.notFound()
      ))
    }
  }

  // --- JSON API: list with filters + pagination ---
  def list(
      roast:          Option[String],
      origin:         Option[String],
      minPriceCents:  Option[Int],
      maxPriceCents:  Option[Int],
      page:           Option[Int],
  ): Action[AnyContent] = Action.async {
    val pageNum   = page.getOrElse(1).max(1)
    val pageSize  = 6
    val offset    = (pageNum - 1) * pageSize

    val baseQuery = Coffees.query

    val filtered = baseQuery.filter { c =>
      val roastFilter       = roast.map(r => c.roastType === r).getOrElse(true.bind: Rep[Boolean])
      val originFilter      = origin.map(o => c.origin like s"%${o}%").getOrElse(true.bind: Rep[Boolean])
      val minPriceFilter    = minPriceCents.map(p => c.priceCents >= p).getOrElse(true.bind: Rep[Boolean])
      val maxPriceFilter    = maxPriceCents.map(p => c.priceCents <= p).getOrElse(true.bind: Rep[Boolean])
      roastFilter && originFilter && minPriceFilter && maxPriceFilter
    }

    val countQuery = filtered.length.result
    val dataQuery  = filtered.sortBy(_.name).drop(offset).take(pageSize).result

    db.run(countQuery zip dataQuery).map { case (total, coffees) =>
      Ok(Json.obj(
        "coffees"    -> Json.toJson(coffees),
        "page"       -> pageNum,
        "pageSize"   -> pageSize,
        "total"      -> total,
        "totalPages" -> math.ceil(total.toDouble / pageSize).toInt,
      ))
    }
  }

  // --- JSON API: single product ---
  def apiShow(id: Long): Action[AnyContent] = Action.async {
    db.run(Coffees.query.filter(_.id === id).result.headOption).map {
      case Some(c) => Ok(Json.toJson(c))
      case None    => NotFound(Json.obj("error" -> "Not found"))
    }
  }
}
