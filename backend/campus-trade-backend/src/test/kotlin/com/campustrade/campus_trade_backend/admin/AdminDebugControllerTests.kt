package com.campustrade.campus_trade_backend.admin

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
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import kotlin.test.assertEquals

@SpringBootTest(
	properties = [
		"spring.datasource.url=jdbc:h2:mem:campus_trade_debug_controller;MODE=MySQL;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1",
		"campus-trade.debug.enabled=true",
		"campus-trade.debug.admin.username=debug_controller_admin",
		"campus-trade.debug.admin.password=ControllerAdmin@2026",
		"campus-trade.debug.admin.nickname=调试管理员",
	],
)
@AutoConfigureMockMvc
class AdminDebugControllerTests {
	@Autowired
	private lateinit var mockMvc: MockMvc

	@Autowired
	private lateinit var jdbcTemplate: JdbcTemplate

	@Autowired
	private lateinit var jwtTokenService: JwtTokenService

	@BeforeEach
	fun cleanData(): Unit {
		jdbcTemplate.execute("DELETE FROM trade_appointments")
		jdbcTemplate.execute("DELETE FROM product_messages")
		jdbcTemplate.execute("DELETE FROM favorites")
		jdbcTemplate.execute("DELETE FROM product_audit_records")
		jdbcTemplate.execute("DELETE FROM product_images")
		jdbcTemplate.execute("DELETE FROM products")
		jdbcTemplate.execute("DELETE FROM product_categories")
		jdbcTemplate.execute("DELETE FROM users")
	}

	@Test
	fun getStatusReturnsDebugSummary(): Unit {
		mockMvc.perform(
			get("/api/admin/debug/status")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.enabled").value(true))
			.andExpect(jsonPath("$.data.adminUsername").value("debug_controller_admin"))
			.andExpect(jsonPath("$.data.demoCategoryCount").value(0))
			.andExpect(jsonPath("$.data.demoUserCount").value(0))
			.andExpect(jsonPath("$.data.demoProductCount").value(0))
	}

	@Test
	fun debugApisRejectUserRole(): Unit {
		mockMvc.perform(
			get("/api/admin/debug/status")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isForbidden)
			.andExpect(jsonPath("$.code").value(40300))
			.andExpect(jsonPath("$.message").value("无权限访问"))
	}

	@Test
	fun seedCreatesDemoDataIdempotently(): Unit {
		mockMvc.perform(
			post("/api/admin/debug/seed")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.createdCategoryCount").value(3))
			.andExpect(jsonPath("$.data.createdUserCount").value(2))
			.andExpect(jsonPath("$.data.createdProductCount").value(2))
			.andExpect(jsonPath("$.data.status.demoCategoryCount").value(3))
			.andExpect(jsonPath("$.data.status.demoUserCount").value(2))
			.andExpect(jsonPath("$.data.status.demoProductCount").value(2))

		mockMvc.perform(
			post("/api/admin/debug/seed")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.createdCategoryCount").value(0))
			.andExpect(jsonPath("$.data.createdUserCount").value(0))
			.andExpect(jsonPath("$.data.createdProductCount").value(0))
			.andExpect(jsonPath("$.data.status.demoCategoryCount").value(3))
			.andExpect(jsonPath("$.data.status.demoUserCount").value(2))
			.andExpect(jsonPath("$.data.status.demoProductCount").value(2))

		assertEquals(3L, countRows("product_categories"))
		assertEquals(2L, countRows("users"))
		assertEquals(2L, countRows("products"))
		assertEquals(2L, countRows("product_images"))
		assertEquals(1L, countProductsByStatus("PENDING_REVIEW"))
		assertEquals(1L, countProductsByStatus("ON_SHELF"))
	}

	private fun countRows(tableName: String): Long {
		return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM $tableName", Long::class.java) ?: 0L
	}

	private fun countProductsByStatus(status: String): Long {
		return jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM products WHERE status = ?",
			Long::class.java,
			status,
		) ?: 0L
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
