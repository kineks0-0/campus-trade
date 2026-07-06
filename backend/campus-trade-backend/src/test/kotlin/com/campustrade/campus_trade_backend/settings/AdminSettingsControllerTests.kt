package com.campustrade.campus_trade_backend.settings

import com.campustrade.campus_trade_backend.auth.service.JwtTokenService
import com.campustrade.campus_trade_backend.user.domain.UserAccount
import com.campustrade.campus_trade_backend.user.enums.UserRole
import java.time.LocalDateTime
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest(
	properties = [
		"spring.datasource.url=jdbc:h2:mem:campus_trade_admin_settings;MODE=MySQL;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1",
	],
)
@AutoConfigureMockMvc
class AdminSettingsControllerTests {
	@Autowired
	private lateinit var mockMvc: MockMvc

	@Autowired
	private lateinit var jdbcTemplate: JdbcTemplate

	@Autowired
	private lateinit var jwtTokenService: JwtTokenService

	@BeforeEach
	fun cleanSettings(): Unit {
		jdbcTemplate.execute("DELETE FROM platform_settings")
	}

	@Test
	fun getSettingsReturnsDefaultValues(): Unit {
		mockMvc.perform(
			get("/api/admin/settings")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.autoApproveProductReview").value(false))
	}

	@Test
	fun updateSettingsPersistsAutoApproveFlag(): Unit {
		mockMvc.perform(
			put("/api/admin/settings")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content(settingsJson(autoApproveProductReview = true)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.autoApproveProductReview").value(true))

		mockMvc.perform(
			get("/api/admin/settings")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.autoApproveProductReview").value(true))

		mockMvc.perform(
			put("/api/admin/settings")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content(settingsJson(autoApproveProductReview = false)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.autoApproveProductReview").value(false))
	}

	@Test
	fun settingsEndpointsRejectUserRole(): Unit {
		mockMvc.perform(
			get("/api/admin/settings")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isForbidden)
			.andExpect(jsonPath("$.code").value(40300))
			.andExpect(jsonPath("$.message").value("无权限访问"))
	}

	private fun settingsJson(autoApproveProductReview: Boolean): String {
		return """
			{
			  "autoApproveProductReview": $autoApproveProductReview
			}
			""".trimIndent()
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
		private const val USER_ID: Long = 1001
	}
}
