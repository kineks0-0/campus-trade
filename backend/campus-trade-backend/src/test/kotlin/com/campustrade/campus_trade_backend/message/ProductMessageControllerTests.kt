package com.campustrade.campus_trade_backend.message

import com.campustrade.campus_trade_backend.auth.service.JwtTokenService
import com.campustrade.campus_trade_backend.category.entity.ProductCategoryEntity
import com.campustrade.campus_trade_backend.category.mapper.ProductCategoryMapper
import com.campustrade.campus_trade_backend.message.entity.ProductMessageEntity
import com.campustrade.campus_trade_backend.message.mapper.ProductMessageMapper
import com.campustrade.campus_trade_backend.product.entity.ProductEntity
import com.campustrade.campus_trade_backend.product.entity.ProductImageEntity
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import com.campustrade.campus_trade_backend.product.mapper.ProductImageMapper
import com.campustrade.campus_trade_backend.product.mapper.ProductMapper
import com.campustrade.campus_trade_backend.user.domain.UserAccount
import com.campustrade.campus_trade_backend.user.enums.UserRole
import java.math.BigDecimal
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class ProductMessageControllerTests {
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
	private lateinit var productMessageMapper: ProductMessageMapper

	@Autowired
	private lateinit var jwtTokenService: JwtTokenService

	@BeforeEach
	fun cleanData(): Unit {
		jdbcTemplate.execute("DELETE FROM product_messages")
		jdbcTemplate.execute("DELETE FROM favorites")
		jdbcTemplate.execute("DELETE FROM product_audit_records")
		jdbcTemplate.execute("DELETE FROM product_images")
		jdbcTemplate.execute("DELETE FROM products")
		jdbcTemplate.execute("DELETE FROM product_categories")
		jdbcTemplate.execute("DELETE FROM users")
		insertUser(id = USER_ID, username = "user", nickname = "李四", role = UserRole.USER)
		insertUser(id = OTHER_USER_ID, username = "other_user", nickname = "王五", role = UserRole.USER)
		insertUser(id = SELLER_ID, username = "seller", nickname = "卖家", role = UserRole.USER)
		insertUser(id = ADMIN_ID, username = "admin", nickname = "管理员", role = UserRole.ADMIN)
	}

	@Test
	fun listProductMessagesReturnsMessagesWithoutAuthentication(): Unit {
		val productId = insertProduct(status = ProductStatus.ON_SHELF)
		val firstMessageId = insertMessage(
			productId = productId,
			userId = USER_ID,
			content = "请问可以今天下午交易吗？",
		)
		insertMessage(
			productId = productId,
			userId = OTHER_USER_ID,
			content = "排队咨询。",
		)

		mockMvc.perform(
			get("/api/products/$productId/messages")
				.param("page", "1")
				.param("size", "10"),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.total").value(2))
			.andExpect(jsonPath("$.data.records[0].id").value(firstMessageId))
			.andExpect(jsonPath("$.data.records[0].productId").value(productId))
			.andExpect(jsonPath("$.data.records[0].userId").value(USER_ID))
			.andExpect(jsonPath("$.data.records[0].nickname").value("李四"))
			.andExpect(jsonPath("$.data.records[0].content").value("请问可以今天下午交易吗？"))
			.andExpect(jsonPath("$.data.records[0].createdAt").isString)
	}

	@Test
	fun createProductMessageStoresTrimmedContent(): Unit {
		val productId = insertProduct(status = ProductStatus.ON_SHELF)

		mockMvc.perform(
			post("/api/products/$productId/messages")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"content":"  请问可以今天下午交易吗？  "}"""),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.id").isNumber)
			.andExpect(jsonPath("$.data.productId").value(productId))

		mockMvc.perform(get("/api/products/$productId/messages"))
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.total").value(1))
			.andExpect(jsonPath("$.data.records[0].content").value("请问可以今天下午交易吗？"))
			.andExpect(jsonPath("$.data.records[0].nickname").value("李四"))
	}

	@Test
	fun createProductMessageRejectsBlankContent(): Unit {
		val productId = insertProduct(status = ProductStatus.ON_SHELF)

		mockMvc.perform(
			post("/api/products/$productId/messages")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"content":"   "}"""),
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.code").value(44002))
			.andExpect(jsonPath("$.message").value("留言内容不能为空"))
	}

	@Test
	fun productMessagesRejectNonOnShelfProduct(): Unit {
		val productId = insertProduct(status = ProductStatus.PENDING_REVIEW)

		mockMvc.perform(get("/api/products/$productId/messages"))
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(43001))
			.andExpect(jsonPath("$.message").value("商品未上架"))

		mockMvc.perform(
			post("/api/products/$productId/messages")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"content":"请问可以交易吗？"}"""),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(43001))
			.andExpect(jsonPath("$.message").value("商品未上架"))
	}

	@Test
	fun listProductMessagesRejectsInvalidPage(): Unit {
		val productId = insertProduct(status = ProductStatus.ON_SHELF)

		mockMvc.perform(
			get("/api/products/$productId/messages")
				.param("page", "0"),
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.code").value(40003))
			.andExpect(jsonPath("$.message").value("分页参数不合法"))
	}

	@Test
	fun createProductMessageRejectsAdminRole(): Unit {
		val productId = insertProduct(status = ProductStatus.ON_SHELF)

		mockMvc.perform(
			post("/api/products/$productId/messages")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"content":"请问可以交易吗？"}"""),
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

	private fun insertProduct(status: ProductStatus): Long {
		val now = LocalDateTime.now()
		val product = ProductEntity.newProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(),
			title = uniqueName("留言商品"),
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
				imageUrl = "/uploads/products/message-cover.jpg",
				sortOrder = 0,
				now = now,
			),
		)
		return productId
	}

	private fun insertMessage(productId: Long, userId: Long, content: String): Long {
		val entity = ProductMessageEntity.newMessage(
			productId = productId,
			userId = userId,
			content = content,
			now = LocalDateTime.now(),
		)
		productMessageMapper.insert(entity)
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

	private fun uniqueName(prefix: String): String {
		return "${prefix}_${System.nanoTime()}"
	}

	private companion object {
		private const val USER_ID: Long = 1001
		private const val OTHER_USER_ID: Long = 1002
		private const val SELLER_ID: Long = 1003
		private const val ADMIN_ID: Long = 9001
	}
}
