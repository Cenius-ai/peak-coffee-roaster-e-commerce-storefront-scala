package controllers

import play.api.mvc._
import play.api.db.slick.{DatabaseConfigProvider, HasDatabaseConfigProvider}
import slick.jdbc.JdbcProfile
import models._
import javax.inject.Inject
import scala.concurrent.ExecutionContext

class HomeController @Inject() (
    protected val dbConfigProvider: DatabaseConfigProvider,
    val controllerComponents:       ControllerComponents,
)(using ec: ExecutionContext)
    extends BaseController
    with HasDatabaseConfigProvider[JdbcProfile] {

  import profile.api._

  def index(): Action[AnyContent] = Action.async { implicit request =>
    db.run(Coffees.query.sortBy(_.name).result).map { coffees =>
      Ok(views.html.coffee.list(coffees.toSeq))
    }
  }
}
