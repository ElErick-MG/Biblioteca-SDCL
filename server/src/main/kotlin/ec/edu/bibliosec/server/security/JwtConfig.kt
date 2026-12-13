package ec.edu.bibliosec.server.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import java.util.Base64
import java.util.Date

object JwtConfig {

    const val ISSUER = "bibliosec-server"
    const val AUDIENCE = "bibliosec-client"
    const val REALM = "BiblioSec API"

    const val EXPIRACION_SEGUNDOS = 900L

    private val secret = Base64.getDecoder().decode(
        System.getenv("JWT_SECRET")
            ?: error("JWT_SECRET no configurado")
    ).also {
        require(it.size >= 32) {
            "JWT_SECRET debe tener al menos 256 bits"
        }
    }

    private val algorithm = Algorithm.HMAC256(secret)

    val verifier = JWT.require(algorithm)
        .withIssuer(ISSUER)
        .withAudience(AUDIENCE)
        .withClaimPresence("exp")
        .build()

    fun generarToken(usuarioId: Long): String {

        val ahora = System.currentTimeMillis()

        return JWT.create()
            .withIssuer(ISSUER)
            .withAudience(AUDIENCE)
            .withSubject(usuarioId.toString())
            .withIssuedAt(Date(ahora))
            .withExpiresAt(
                Date(ahora + EXPIRACION_SEGUNDOS * 1000)
            )
            .sign(algorithm)
    }
}