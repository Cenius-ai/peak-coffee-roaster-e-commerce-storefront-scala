package loader

import play.api.{ApplicationLoader, Configuration}
import play.api.inject.guice.GuiceApplicationLoader
import java.security.SecureRandom
import java.util.Base64

/**
 * Custom ApplicationLoader that generates an ephemeral random
 * play.http.secret.key when the PLAY_SECRET_KEY env var is absent
 * so the app boots with no env vars set and never ships a hardcoded secret.
 */
class AppLoader extends ApplicationLoader {

  private val delegate = new GuiceApplicationLoader()

  override def load(context: ApplicationLoader.Context): play.api.Application = {
    val config = context.initialConfiguration

    val effectiveConfig =
      if (sys.env.contains("PLAY_SECRET_KEY") ||
          config.getOptional[String]("play.http.secret.key").isDefined) {
        config
      } else {
        val random  = new SecureRandom()
        val bytes   = new Array[Byte](32)
        random.nextBytes(bytes)
        val secret  = Base64.getUrlEncoder.withoutPadding().encodeToString(bytes)
        val secretConfig = Configuration("play.http.secret.key" -> secret)
        config.withFallback(secretConfig)
      }

    delegate.load(context.copy(initialConfiguration = effectiveConfig))
  }
}
