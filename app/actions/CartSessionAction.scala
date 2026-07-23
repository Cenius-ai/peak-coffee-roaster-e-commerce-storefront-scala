package actions

import play.api.mvc._
import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

/**
 * Wrapped request that carries an authenticated cart session ID.
 * Every OrderController route requires this — the session ID is the
 * guest identity in this checkout-only app (no user accounts by design).
 */
class CartSessionRequest[A](
    val cartSessionId: String,
    request:           Request[A],
) extends WrappedRequest[A](request)

/**
 * Action refiner that authenticates every request by requiring a
 * non-empty cart session ID.  If the session is absent the user is
 * redirected to the cart page, which auto-creates a session.
 *
 * This is the authentication boundary for all order routes —
 * no request reaches the controller without a valid session.
 */
class CartSessionAction @Inject() (
    val parser: BodyParsers.Default,
)(using ec: ExecutionContext)
    extends ActionBuilder[CartSessionRequest, AnyContent]
    with ActionRefiner[Request, CartSessionRequest] {

  override protected def executionContext: ExecutionContext = ec

  private val CART_SESSION_KEY = "cartSessionId"

  override protected def refine[A](
      request: Request[A],
  ): Future[Either[Result, CartSessionRequest[A]]] = {
    request.session.get(CART_SESSION_KEY).filter(_.nonEmpty) match {
      case Some(sid) =>
        Future.successful(Right(new CartSessionRequest(sid, request)))
      case None =>
        Future.successful(
          Left(Results.Redirect(controllers.routes.CartController.show()))
        )
    }
  }
}
