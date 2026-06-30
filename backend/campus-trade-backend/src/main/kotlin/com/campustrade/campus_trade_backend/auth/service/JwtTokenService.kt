package com.campustrade.campus_trade_backend.auth.service

import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import com.campustrade.campus_trade_backend.user.domain.UserAccount
import com.campustrade.campus_trade_backend.user.enums.UserRole
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.Instant
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper

@Service
class JwtTokenService(
	private val objectMapper: ObjectMapper,
	@Value("\${campus-trade.jwt.secret}") private val secret: String,
	@Value("\${campus-trade.jwt.expiration-seconds}") private val expirationSeconds: Long,
) {
	private val encoder = Base64.getUrlEncoder().withoutPadding()
	private val decoder = Base64.getUrlDecoder()

	fun generateToken(user: UserAccount): String {
		val now = Instant.now().epochSecond
		val header = JwtHeader(alg = "HS256", typ = "JWT")
		val payload = JwtPayload(
			sub = user.id.toString(),
			username = user.username,
			role = user.role.name,
			iat = now,
			exp = now + expirationSeconds,
		)

		val encodedHeader = encodeJson(header)
		val encodedPayload = encodeJson(payload)
		val signingInput = "$encodedHeader.$encodedPayload"
		val signature = sign(signingInput)
		return "$signingInput.$signature"
	}

	fun parseToken(token: String): AuthenticatedUserPrincipal? {
		val parts = token.split(".")
		if (parts.size != 3) {
			return null
		}

		val signingInput = "${parts[0]}.${parts[1]}"
		val expectedSignature = sign(signingInput)
		if (!MessageDigest.isEqual(expectedSignature.toByteArray(StandardCharsets.UTF_8), parts[2].toByteArray(StandardCharsets.UTF_8))) {
			return null
		}

		val payload = runCatching {
			objectMapper.readValue(String(decoder.decode(parts[1]), StandardCharsets.UTF_8), JwtPayload::class.java)
		}.getOrNull() ?: return null

		if (payload.exp <= Instant.now().epochSecond) {
			return null
		}

		val role = runCatching { UserRole.valueOf(payload.role) }.getOrNull() ?: return null
		val userId = payload.sub.toLongOrNull() ?: return null
		return AuthenticatedUserPrincipal(
			id = userId,
			username = payload.username,
			role = role,
		)
	}

	private fun encodeJson(value: JwtJsonPayload): String {
		return encoder.encodeToString(objectMapper.writeValueAsBytes(value))
	}

	private fun sign(signingInput: String): String {
		val mac = Mac.getInstance("HmacSHA256")
		val secretKey = SecretKeySpec(secret.toByteArray(StandardCharsets.UTF_8), "HmacSHA256")
		mac.init(secretKey)
		return encoder.encodeToString(mac.doFinal(signingInput.toByteArray(StandardCharsets.UTF_8)))
	}
}

private sealed interface JwtJsonPayload

private data class JwtHeader(
	val alg: String,
	val typ: String,
) : JwtJsonPayload

private data class JwtPayload(
	val sub: String,
	val username: String,
	val role: String,
	val iat: Long,
	val exp: Long,
) : JwtJsonPayload
