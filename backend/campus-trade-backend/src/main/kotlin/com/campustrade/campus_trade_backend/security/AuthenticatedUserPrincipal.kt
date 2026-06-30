package com.campustrade.campus_trade_backend.security

import com.campustrade.campus_trade_backend.user.enums.UserRole
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority

data class AuthenticatedUserPrincipal(
	val id: Long,
	val username: String,
	val role: UserRole,
) {
	fun authorities(): Collection<GrantedAuthority> {
		return listOf(SimpleGrantedAuthority("ROLE_${role.name}"))
	}
}
