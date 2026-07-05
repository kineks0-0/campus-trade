package com.campustrade.campus_trade_backend.trade

import com.campustrade.campus_trade_backend.auth.service.JwtTokenService
import com.campustrade.campus_trade_backend.category.entity.ProductCategoryEntity
import com.campustrade.campus_trade_backend.category.mapper.ProductCategoryMapper
import com.campustrade.campus_trade_backend.product.entity.ProductEntity
import com.campustrade.campus_trade_backend.product.entity.ProductImageEntity
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import com.campustrade.campus_trade_backend.product.mapper.ProductImageMapper
import com.campustrade.campus_trade_backend.product.mapper.ProductMapper
import com.campustrade.campus_trade_backend.trade.entity.TradeAppointmentEntity
import com.campustrade.campus_trade_backend.trade.enums.TradeAppointmentStatus
import com.campustrade.campus_trade_backend.trade.mapper.TradeAppointmentMapper
import com.campustrade.campus_trade_backend.user.domain.UserAccount
import com.campustrade.campus_trade_backend.user.enums.UserRole
import java.math.BigDecimal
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
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class TradeAppointmentControllerTests {
	@Autowired
	private lateinit var mockMvc: MockMvc

	@Autowired
	private lateinit var jdbcTemplate: JdbcTemplate

	@Autowired
	private lateinit var productCategoryMapper: ProductCategoryMapper

	@Autowired
	private lateinit var productMapper: ProductMapper

	@Autowired
	private lateinit var productImageMapper: ProductImageMapper

	@Autowired
	private lateinit var tradeAppointmentMapper: TradeAppointmentMapper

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
		insertUser(id = BUYER_ID, username = "buyer", nickname = "李四", role = UserRole.USER)
		insertUser(id = OTHER_BUYER_ID, username = "other_buyer", nickname = "王五", role = UserRole.USER)
		insertUser(id = SELLER_ID, username = "seller", nickname = "张三", role = UserRole.USER)
		insertUser(id = UNRELATED_USER_ID, username = "unrelated", nickname = "赵六", role = UserRole.USER)
		insertUser(id = ADMIN_ID, username = "admin", nickname = "管理员", role = UserRole.ADMIN)
	}

	@Test
	fun createTradeAppointmentAndListByBuyerAndSeller(): Unit {
		val productTitle = uniqueName("Java 编程思想")
		val productId = insertProduct(
			sellerId = SELLER_ID,
			title = productTitle,
			status = ProductStatus.ON_SHELF,
		)

		mockMvc.perform(
			post("/api/user/trade-appointments")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, BUYER_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content(createAppointmentJson(productId = productId)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.id").isNumber)
			.andExpect(jsonPath("$.data.status").value("PENDING_SELLER_CONFIRMATION"))

		mockMvc.perform(
			get("/api/user/trade-appointments")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, BUYER_ID))
				.param("role", "BUYER")
				.param("status", "PENDING_SELLER_CONFIRMATION")
				.param("page", "1")
				.param("size", "10"),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.total").value(1))
			.andExpect(jsonPath("$.data.records[0].productId").value(productId))
			.andExpect(jsonPath("$.data.records[0].productTitle").value(productTitle))
			.andExpect(jsonPath("$.data.records[0].buyerId").value(BUYER_ID))
			.andExpect(jsonPath("$.data.records[0].buyerNickname").value("李四"))
			.andExpect(jsonPath("$.data.records[0].sellerId").value(SELLER_ID))
			.andExpect(jsonPath("$.data.records[0].sellerNickname").value("张三"))
			.andExpect(jsonPath("$.data.records[0].status").value("PENDING_SELLER_CONFIRMATION"))
			.andExpect(jsonPath("$.data.records[0].appointmentTime").value("2026-06-29 16:00:00"))
			.andExpect(jsonPath("$.data.records[0].appointmentPlace").value("图书馆门口"))
			.andExpect(jsonPath("$.data.records[0].remark").value("可以现金交易"))
			.andExpect(jsonPath("$.data.records[0].createdAt").isString)

		mockMvc.perform(
			get("/api/user/trade-appointments")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, SELLER_ID))
				.param("role", "SELLER"),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.total").value(1))
			.andExpect(jsonPath("$.data.records[0].productId").value(productId))
	}

	@Test
	fun createTradeAppointmentRejectsOwnProduct(): Unit {
		val productId = insertProduct(
			sellerId = BUYER_ID,
			title = uniqueName("自己的商品"),
			status = ProductStatus.ON_SHELF,
		)

		mockMvc.perform(
			post("/api/user/trade-appointments")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, BUYER_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content(createAppointmentJson(productId = productId)),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(43005))
			.andExpect(jsonPath("$.message").value("不能购买自己发布的商品"))
	}

	@Test
	fun createTradeAppointmentRejectsNonOnShelfProduct(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			title = uniqueName("待审核商品"),
			status = ProductStatus.PENDING_REVIEW,
		)

		mockMvc.perform(
			post("/api/user/trade-appointments")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, BUYER_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content(createAppointmentJson(productId = productId)),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(43001))
			.andExpect(jsonPath("$.message").value("商品未上架"))
	}

	@Test
	fun createTradeAppointmentRejectsDuplicateUnfinishedAppointment(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			title = uniqueName("重复预约商品"),
			status = ProductStatus.ON_SHELF,
		)
		insertAppointment(
			productId = productId,
			buyerId = BUYER_ID,
			sellerId = SELLER_ID,
			status = TradeAppointmentStatus.PENDING_SELLER_CONFIRMATION,
		)

		mockMvc.perform(
			post("/api/user/trade-appointments")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, BUYER_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content(createAppointmentJson(productId = productId)),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(45005))
			.andExpect(jsonPath("$.message").value("已存在未完成交易预约"))
	}

	@Test
	fun sellerConfirmsPendingTradeAppointment(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			title = uniqueName("确认预约商品"),
			status = ProductStatus.ON_SHELF,
		)
		val appointmentId = insertAppointment(
			productId = productId,
			buyerId = BUYER_ID,
			sellerId = SELLER_ID,
			status = TradeAppointmentStatus.PENDING_SELLER_CONFIRMATION,
		)

		mockMvc.perform(
			patch("/api/user/trade-appointments/$appointmentId/confirm")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, SELLER_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.id").value(appointmentId))
			.andExpect(jsonPath("$.data.status").value("CONFIRMED"))

		assertEquals("CONFIRMED", appointmentStatus(appointmentId))
	}

	@Test
	fun confirmTradeAppointmentRejectsBuyerAndUnrelatedUser(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			title = uniqueName("确认拒绝商品"),
			status = ProductStatus.ON_SHELF,
		)
		val appointmentId = insertAppointment(
			productId = productId,
			buyerId = BUYER_ID,
			sellerId = SELLER_ID,
			status = TradeAppointmentStatus.PENDING_SELLER_CONFIRMATION,
		)

		mockMvc.perform(
			patch("/api/user/trade-appointments/$appointmentId/confirm")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, BUYER_ID)),
		)
			.andExpect(status().isForbidden)
			.andExpect(jsonPath("$.code").value(45003))
			.andExpect(jsonPath("$.message").value("只有卖家可以确认交易预约"))

		mockMvc.perform(
			patch("/api/user/trade-appointments/$appointmentId/confirm")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, UNRELATED_USER_ID)),
		)
			.andExpect(status().isForbidden)
			.andExpect(jsonPath("$.code").value(45002))
			.andExpect(jsonPath("$.message").value("不能处理无关交易预约"))
	}

	@Test
	fun buyerCancelsPendingTradeAppointment(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			title = uniqueName("取消预约商品"),
			status = ProductStatus.ON_SHELF,
		)
		val appointmentId = insertAppointment(
			productId = productId,
			buyerId = BUYER_ID,
			sellerId = SELLER_ID,
			status = TradeAppointmentStatus.PENDING_SELLER_CONFIRMATION,
		)

		mockMvc.perform(
			patch("/api/user/trade-appointments/$appointmentId/cancel")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, BUYER_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.id").value(appointmentId))
			.andExpect(jsonPath("$.data.status").value("CANCELLED"))

		assertEquals("CANCELLED", appointmentStatus(appointmentId))
	}

	@Test
	fun completeConfirmedTradeAppointmentSellsProductAndCancelsOtherUnfinishedAppointments(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			title = uniqueName("完成交易商品"),
			status = ProductStatus.ON_SHELF,
		)
		val completedAppointmentId = insertAppointment(
			productId = productId,
			buyerId = BUYER_ID,
			sellerId = SELLER_ID,
			status = TradeAppointmentStatus.CONFIRMED,
		)
		val cancelledAppointmentId = insertAppointment(
			productId = productId,
			buyerId = OTHER_BUYER_ID,
			sellerId = SELLER_ID,
			status = TradeAppointmentStatus.PENDING_SELLER_CONFIRMATION,
		)

		mockMvc.perform(
			patch("/api/user/trade-appointments/$completedAppointmentId/complete")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, SELLER_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.id").value(completedAppointmentId))
			.andExpect(jsonPath("$.data.status").value("COMPLETED"))
			.andExpect(jsonPath("$.data.productId").value(productId))
			.andExpect(jsonPath("$.data.productStatus").value("SOLD"))

		assertEquals("COMPLETED", appointmentStatus(completedAppointmentId))
		assertEquals("CANCELLED", appointmentStatus(cancelledAppointmentId))
		assertEquals("SOLD", productStatus(productId))
	}

	@Test
	fun completeTradeAppointmentRejectsBuyerAndInvalidStatus(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			title = uniqueName("完成拒绝商品"),
			status = ProductStatus.ON_SHELF,
		)
		val confirmedAppointmentId = insertAppointment(
			productId = productId,
			buyerId = BUYER_ID,
			sellerId = SELLER_ID,
			status = TradeAppointmentStatus.CONFIRMED,
		)
		val pendingAppointmentId = insertAppointment(
			productId = productId,
			buyerId = OTHER_BUYER_ID,
			sellerId = SELLER_ID,
			status = TradeAppointmentStatus.PENDING_SELLER_CONFIRMATION,
		)

		mockMvc.perform(
			patch("/api/user/trade-appointments/$confirmedAppointmentId/complete")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, BUYER_ID)),
		)
			.andExpect(status().isForbidden)
			.andExpect(jsonPath("$.code").value(45004))
			.andExpect(jsonPath("$.message").value("只有卖家可以确认交易完成"))

		mockMvc.perform(
			patch("/api/user/trade-appointments/$pendingAppointmentId/complete")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, SELLER_ID)),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(45001))
			.andExpect(jsonPath("$.message").value("交易预约状态不允许执行该操作"))
	}

	@Test
	fun listMyTradeAppointmentsRejectsInvalidRoleAndPage(): Unit {
		mockMvc.perform(
			get("/api/user/trade-appointments")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, BUYER_ID))
				.param("role", "OWNER"),
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.code").value(40001))
			.andExpect(jsonPath("$.message").value("请求参数类型错误"))

		mockMvc.perform(
			get("/api/user/trade-appointments")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, BUYER_ID))
				.param("page", "0"),
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.code").value(40003))
			.andExpect(jsonPath("$.message").value("分页参数不合法"))
	}

	@Test
	fun tradeAppointmentEndpointsRejectAdminRole(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			title = uniqueName("管理员拒绝商品"),
			status = ProductStatus.ON_SHELF,
		)

		mockMvc.perform(
			post("/api/user/trade-appointments")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content(createAppointmentJson(productId = productId)),
		)
			.andExpect(status().isForbidden)
			.andExpect(jsonPath("$.code").value(40300))
			.andExpect(jsonPath("$.message").value("无权限访问"))
	}

	private fun insertUser(id: Long, username: String, nickname: String, role: UserRole): Unit {
		val now = LocalDateTime.now()
		jdbcTemplate.update(
			"""
			INSERT INTO users (id, username, password_hash, nickname, role, created_at, updated_at)
			VALUES (?, ?, ?, ?, ?, ?, ?)
			""".trimIndent(),
			id,
			username,
			"unused",
			nickname,
			role.name,
			now,
			now,
		)
	}

	private fun insertCategory(): Long {
		val now = LocalDateTime.now()
		val entity = ProductCategoryEntity.newCategory(
			name = uniqueName("category"),
			sortOrder = 10,
			now = now,
		)
		productCategoryMapper.insert(entity)
		return requireNotNull(entity.id)
	}

	private fun insertProduct(sellerId: Long, title: String, status: ProductStatus): Long {
		val now = LocalDateTime.now()
		val product = ProductEntity.newProduct(
			sellerId = sellerId,
			categoryId = insertCategory(),
			title = title,
			description = "教材保存良好，支持校内面交。",
			price = BigDecimal("35.00"),
			status = status,
			now = now,
		)
		productMapper.insert(product)
		val productId = requireNotNull(product.id)
		productImageMapper.insert(
			ProductImageEntity.newImage(
				productId = productId,
				imageUrl = "/uploads/products/trade-cover.jpg",
				sortOrder = 0,
				now = now,
			),
		)
		return productId
	}

	private fun insertAppointment(
		productId: Long,
		buyerId: Long,
		sellerId: Long,
		status: TradeAppointmentStatus,
	): Long {
		val now = LocalDateTime.now()
		val entity = TradeAppointmentEntity.newAppointment(
			productId = productId,
			buyerId = buyerId,
			sellerId = sellerId,
			status = status,
			appointmentTime = LocalDateTime.of(2026, 6, 29, 16, 0, 0),
			appointmentPlace = "图书馆门口",
			remark = "可以现金交易",
			now = now,
		)
		if (status == TradeAppointmentStatus.CONFIRMED) {
			entity.confirmedAt = now
		}
		if (status == TradeAppointmentStatus.CANCELLED) {
			entity.cancelledAt = now
		}
		if (status == TradeAppointmentStatus.COMPLETED) {
			entity.completedAt = now
		}
		tradeAppointmentMapper.insert(entity)
		return requireNotNull(entity.id)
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

	private fun createAppointmentJson(productId: Long): String {
		return """
			{
			  "productId": $productId,
			  "appointmentTime": "2026-06-29 16:00:00",
			  "appointmentPlace": " 图书馆门口 ",
			  "remark": " 可以现金交易 "
			}
			""".trimIndent()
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

	private fun uniqueName(prefix: String): String {
		return "${prefix}_${System.nanoTime()}"
	}

	private companion object {
		private const val BUYER_ID: Long = 1001
		private const val OTHER_BUYER_ID: Long = 1002
		private const val SELLER_ID: Long = 1003
		private const val UNRELATED_USER_ID: Long = 1004
		private const val ADMIN_ID: Long = 9001
	}
}
