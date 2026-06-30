package com.campustrade.campus_trade_backend.security

import com.campustrade.campus_trade_backend.auth.service.JwtTokenService
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
	private val jwtTokenService: JwtTokenService,
) : OncePerRequestFilter() {
	override fun doFilterInternal(
		request: HttpServletRequest,
		response: HttpServletResponse,
		filterChain: FilterChain,
	): Unit {
		val token = resolveToken(request)
		if (token != null && SecurityContextHolder.getContext().authentication == null) {
			val principal = jwtTokenService.parseToken(token)
			if (principal != null) {
				val authentication = UsernamePasswordAuthenticationToken(
					principal,
					null,
					principal.authorities(),
				)
				SecurityContextHolder.getContext().authentication = authentication
			}
		}

		filterChain.doFilter(request, response)
	}

	private fun resolveToken(request: HttpServletRequest): String? {
		val authorization = request.getHeader("Authorization") ?: return null
		if (!authorization.startsWith(BEARER_PREFIX)) {
			return null
		}

		return authorization.removePrefix(BEARER_PREFIX).trim().ifBlank { null }
	}

	companion object {
		private const val BEARER_PREFIX = "Bearer "
	}
}
