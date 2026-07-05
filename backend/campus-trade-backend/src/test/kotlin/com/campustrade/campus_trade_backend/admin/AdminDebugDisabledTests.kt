package com.campustrade.campus_trade_backend.admin

import com.campustrade.campus_trade_backend.auth.service.JwtTokenService
import com.campustrade.campus_trade_backend.user.domain.UserAccount
import com.campustrade.campus_trade_backend.user.enums.UserRole
import com.campustrade.campus_trade_backend.user.repository.UserRepository
import java.time.LocalDateTime
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpHeaders
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import kotlin.test.assertNull

@SpringBootTest(
	properties = [
		"spring.datasource.url=jdbc:h2:mem:campus_trade_debug_disabled;MODE=MySQL;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1",
		"campus-trade.debug.enabled=false",
		"campus-trade.debug.admin.username=debug_disabled_admin",
	],
)
@AutoConfigureMockMvc
class AdminDebugDisabledTests {
	@Autowired
	private lateinit var mockMvc: MockMvc

	@Autowired
	private lateinit var userRepository: UserRepository

	@Autowired
	private lateinit var jwtTokenService: JwtTokenService

	@Test
	fun debugDisabledDoesNotCreateAdminOnStartup(): Unit {
		assertNull(userRepository.findByUsername("debug_disabled_admin"))
	}

	@Test
	fun seedRejectsWhenDebugDisabled(): Unit {
		mockMvc.perform(
			post("/api/admin/debug/seed")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID)),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(48000))
			.andExpect(jsonPath("$.message").value("调试工具未启用"))
	}

	private fun bearerToken(role: UserRole, userId: Long): String {
		return "Bearer ${jwtTokenService.generateToken(testUser(role = role, userId = userId))}"
	}

	private fun testUser(role: UserRole, userId: Long): UserAccount {
		return UserAccount(
			id = userId,
			username = role.name.lowercase(),
			passwordHash = "unused",
			nickname = role.name,
			role = role,
			createdAt = LocalDateTime.now(),
			updatedAt = LocalDateTime.now(),
		)
	}

	private companion object {
		private const val ADMIN_ID: Long = 9001
	}
}
