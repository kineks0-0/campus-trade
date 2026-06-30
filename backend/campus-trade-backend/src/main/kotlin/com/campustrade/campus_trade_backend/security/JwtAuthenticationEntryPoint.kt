package com.campustrade.campus_trade_backend.security

import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.common.response.ApiResponse
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.MediaType
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.stereotype.Component
import tools.jackson.databind.ObjectMapper

@Component
class JwtAuthenticationEntryPoint(
	private val objectMapper: ObjectMapper,
) : AuthenticationEntryPoint {
	override fun commence(
		request: HttpServletRequest,
		response: HttpServletResponse,
		authException: AuthenticationException,
	): Unit {
		val errorCode = ErrorCode.UNAUTHENTICATED
		response.status = errorCode.httpStatus.value()
		response.contentType = MediaType.APPLICATION_JSON_VALUE
		response.characterEncoding = Charsets.UTF_8.name()
		objectMapper.writeValue(response.writer, ApiResponse.error(errorCode))
	}
}
