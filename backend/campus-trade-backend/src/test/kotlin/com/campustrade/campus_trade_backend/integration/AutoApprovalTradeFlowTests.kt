package com.campustrade.campus_trade_backend.integration

import java.time.LocalDateTime
import kotlin.test.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import tools.jackson.databind.ObjectMapper

@SpringBootTest(
	properties = [
		"spring.datasource.url=jdbc:h2:mem:campus_trade_auto_approval_flow;MODE=MySQL;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1",
	],
)
@AutoConfigureMockMvc
class AutoApprovalTradeFlowTests {
	@Autowired
	private lateinit var mockMvc: MockMvc

	@Autowired
	private lateinit var jdbcTemplate: JdbcTemplate

	@Autowired
	private lateinit var objectMapper: ObjectMapper

	@Autowired
	private lateinit var passwordEncoder: PasswordEncoder

	@BeforeEach
	fun cleanData(): Unit {
		jdbcTemplate.execute("DELETE FROM platform_settings")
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
	fun autoApprovalSupportsCompleteTradeFlow(): Unit {
		insertAdminUser()
		val adminToken = loginToken(username = ADMIN_USERNAME, password = ADMIN_PASSWORD)
		updateAutoApproval(adminToken = adminToken, enabled = true)
		val categoryId = createCategory(adminToken = adminToken)

		val sellerUsername = uniqueUsername("seller")
		val buyerUsername = uniqueUsername("buyer")
		registerUser(username = sellerUsername, nickname = "流程卖家")
		registerUser(username = buyerUsername, nickname = "流程买家")
		val sellerToken = loginToken(username = sellerUsername, password = USER_PASSWORD)
		val buyerToken = loginToken(username = buyerUsername, password = USER_PASSWORD)
		val title = uniqueTitle("自动审批交易商品")

		val productId = publishProduct(
			sellerToken = sellerToken,
			categoryId = categoryId,
			title = title,
		)

		mockMvc.perform(
			get("/api/products")
				.param("keyword", title)
				.param("page", "1")
				.param("size", "10"),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.total").value(1))
			.andExpect(jsonPath("$.data.records[0].id").value(productId))
			.andExpect(jsonPath("$.data.records[0].status").value("ON_SHELF"))

		mockMvc.perform(get("/api/products/$productId"))
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.id").value(productId))
			.andExpect(jsonPath("$.data.status").value("ON_SHELF"))

		mockMvc.perform(
			post("/api/user/favorites/$productId")
				.header(HttpHeaders.AUTHORIZATION, bearer(buyerToken)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.productId").value(productId))

		mockMvc.perform(
			post("/api/products/$productId/messages")
				.header(HttpHeaders.AUTHORIZATION, bearer(buyerToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content(
					"""
					{
					  "content": "可以今天交易吗"
					}
					""".trimIndent(),
				),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.productId").value(productId))

		val appointmentId = createAppointment(buyerToken = buyerToken, productId = productId)
		mockMvc.perform(
			get("/api/user/trade-appointments")
				.header(HttpHeaders.AUTHORIZATION, bearer(sellerToken))
				.param("role", "SELLER")
				.param("page", "1")
				.param("size", "10"),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.total").value(1))
			.andExpect(jsonPath("$.data.records[0].id").value(appointmentId))
			.andExpect(jsonPath("$.data.records[0].productId").value(productId))
			.andExpect(jsonPath("$.data.records[0].status").value("PENDING_SELLER_CONFIRMATION"))

		mockMvc.perform(
			patch("/api/user/trade-appointments/$appointmentId/confirm")
				.header(HttpHeaders.AUTHORIZATION, bearer(sellerToken)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.status").value("CONFIRMED"))

		mockMvc.perform(
			patch("/api/user/trade-appointments/$appointmentId/complete")
				.header(HttpHeaders.AUTHORIZATION, bearer(sellerToken)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.status").value("COMPLETED"))
			.andExpect(jsonPath("$.data.productStatus").value("SOLD"))

		assertEquals("COMPLETED", appointmentStatus(appointmentId))
		assertEquals("SOLD", productStatus(productId))
		assertEquals(1L, favoriteCount())
		assertEquals(1L, productMessageCount())
		assertEquals(1L, autoApprovalRecordCount(productId = productId))
	}

	private fun insertAdminUser(): Unit {
		val now = LocalDateTime.now()
		jdbcTemplate.update(
			"""
			INSERT INTO users (username, password_hash, nickname, role, created_at, updated_at)
			VALUES (?, ?, ?, ?, ?, ?)
			""".trimIndent(),
			ADMIN_USERNAME,
			passwordEncoder.encode(ADMIN_PASSWORD),
			"流程管理员",
			"ADMIN",
			now,
			now,
		)
	}

	private fun updateAutoApproval(adminToken: String, enabled: Boolean): Unit {
		mockMvc.perform(
			put("/api/admin/settings")
				.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content(
					"""
					{
					  "autoApproveProductReview": $enabled
					}
					""".trimIndent(),
				),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.autoApproveProductReview").value(enabled))
	}

	private fun createCategory(adminToken: String): Long {
		val response = mockMvc.perform(
			post("/api/admin/categories")
				.header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content(
					"""
					{
					  "name": "${uniqueTitle("流程分类")}",
					  "sortOrder": 10
					}
					""".trimIndent(),
				),
		)
			.andExpect(status().isOk)
			.andReturn()

		return response.dataLong("id")
	}

	private fun registerUser(username: String, nickname: String): Unit {
		mockMvc.perform(
			post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(
					"""
					{
					  "username": "$username",
					  "password": "$USER_PASSWORD",
					  "nickname": "$nickname"
					}
					""".trimIndent(),
				),
		)
			.andExpect(status().isOk)
	}

	private fun publishProduct(sellerToken: String, categoryId: Long, title: String): Long {
		val response = mockMvc.perform(
			post("/api/user/products")
				.header(HttpHeaders.AUTHORIZATION, bearer(sellerToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content(
					"""
					{
					  "categoryId": $categoryId,
					  "title": "$title",
					  "description": "全流程自动化测试商品，支持校内面交。",
					  "price": 99.00,
					  "imageUrls": [
					    "/uploads/products/flow-cover.jpg"
					  ]
					}
					""".trimIndent(),
				),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.status").value("ON_SHELF"))
			.andReturn()

		return response.dataLong("id")
	}

	private fun createAppointment(buyerToken: String, productId: Long): Long {
		val response = mockMvc.perform(
			post("/api/user/trade-appointments")
				.header(HttpHeaders.AUTHORIZATION, bearer(buyerToken))
				.contentType(MediaType.APPLICATION_JSON)
				.content(
					"""
					{
					  "productId": $productId,
					  "appointmentTime": "2026-07-10 16:00:00",
					  "appointmentPlace": "图书馆门口",
					  "remark": "全流程自动化测试"
					}
					""".trimIndent(),
				),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.status").value("PENDING_SELLER_CONFIRMATION"))
			.andReturn()

		return response.dataLong("id")
	}

	private fun loginToken(username: String, password: String): String {
		val response = mockMvc.perform(
			post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(
					"""
					{
					  "username": "$username",
					  "password": "$password"
					}
					""".trimIndent(),
				),
		)
			.andExpect(status().isOk)
			.andReturn()

		return response.dataString("token")
	}

	private fun org.springframework.test.web.servlet.MvcResult.dataLong(fieldName: String): Long {
		return objectMapper.readTree(response.contentAsString).path("data").path(fieldName).asLong()
	}

	private fun org.springframework.test.web.servlet.MvcResult.dataString(fieldName: String): String {
		return objectMapper.readTree(response.contentAsString).path("data").path(fieldName).asString()
	}

	private fun bearer(token: String): String {
		return "Bearer $token"
	}

	private fun appointmentStatus(appointmentId: Long): String {
		return jdbcTemplate.queryForObject(
			"SELECT status FROM trade_appointments WHERE id = ?",
			String::class.java,
			appointmentId,
		) ?: error("Trade appointment status must exist")
	}

	private fun productStatus(productId: Long): String {
		return jdbcTemplate.queryForObject(
			"SELECT status FROM products WHERE id = ?",
			String::class.java,
			productId,
		) ?: error("Product status must exist")
	}

	private fun favoriteCount(): Long {
		return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM favorites", Long::class.java) ?: 0L
	}

	private fun productMessageCount(): Long {
		return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM product_messages", Long::class.java) ?: 0L
	}

	private fun autoApprovalRecordCount(productId: Long): Long {
		return jdbcTemplate.queryForObject(
			"""
			SELECT COUNT(*)
			FROM product_audit_records
			WHERE product_id = ?
			  AND action_type = 'APPROVE'
			  AND from_status = 'PENDING_REVIEW'
			  AND to_status = 'ON_SHELF'
			  AND reason = '自动通过商品审批'
			""".trimIndent(),
			Long::class.java,
			productId,
		) ?: 0L
	}

	private fun uniqueUsername(prefix: String): String {
		return "${prefix}_${System.nanoTime()}"
	}

	private fun uniqueTitle(prefix: String): String {
		return "${prefix}_${System.nanoTime()}"
	}

	private companion object {
		private const val ADMIN_USERNAME: String = "flow_admin"
		private const val ADMIN_PASSWORD: String = "FlowAdmin@2026"
		private const val USER_PASSWORD: String = "password123"
	}
}
