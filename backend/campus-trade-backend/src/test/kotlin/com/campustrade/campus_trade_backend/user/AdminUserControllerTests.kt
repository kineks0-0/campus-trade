package com.campustrade.campus_trade_backend.user

import com.campustrade.campus_trade_backend.auth.service.JwtTokenService
import com.campustrade.campus_trade_backend.category.entity.ProductCategoryEntity
import com.campustrade.campus_trade_backend.category.mapper.ProductCategoryMapper
import com.campustrade.campus_trade_backend.product.entity.ProductEntity
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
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
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class AdminUserControllerTests {
	@Autowired
	private lateinit var mockMvc: MockMvc

	@Autowired
	private lateinit var jdbcTemplate: JdbcTemplate

	@Autowired
	private lateinit var productCategoryMapper: ProductCategoryMapper

	@Autowired
	private lateinit var productMapper: ProductMapper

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
		insertUser(id = ADMIN_ID, username = "admin", nickname = "管理员", role = UserRole.ADMIN)
		insertUser(id = USER_ID, username = "student001", nickname = "张三", role = UserRole.USER)
		insertUser(id = OTHER_USER_ID, username = "student002", nickname = "李四", role = UserRole.USER)
	}

	@Test
	fun listUsersFiltersByKeywordAndReturnsProductCount(): Unit {
		val categoryId = insertCategory()
		insertProduct(sellerId = USER_ID, categoryId = categoryId, status = ProductStatus.ON_SHELF)
		insertProduct(sellerId = USER_ID, categoryId = categoryId, status = ProductStatus.SOLD)
		insertProduct(sellerId = OTHER_USER_ID, categoryId = categoryId, status = ProductStatus.ON_SHELF)

		mockMvc.perform(
			get("/api/admin/users")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.param("keyword", "student001")
				.param("page", "1")
				.param("size", "10"),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.total").value(1))
			.andExpect(jsonPath("$.data.records[0].id").value(USER_ID))
			.andExpect(jsonPath("$.data.records[0].username").value("student001"))
			.andExpect(jsonPath("$.data.records[0].nickname").value("张三"))
			.andExpect(jsonPath("$.data.records[0].role").value("USER"))
			.andExpect(jsonPath("$.data.records[0].productCount").value(2))
			.andExpect(jsonPath("$.data.records[0].createdAt").isString)
	}

	@Test
	fun listUsersMatchesNickname(): Unit {
		mockMvc.perform(
			get("/api/admin/users")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.param("keyword", "李四"),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.total").value(1))
			.andExpect(jsonPath("$.data.records[0].id").value(OTHER_USER_ID))
			.andExpect(jsonPath("$.data.records[0].productCount").value(0))
	}

	@Test
	fun listUsersRejectsInvalidPage(): Unit {
		mockMvc.perform(
			get("/api/admin/users")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.param("page", "0"),
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.code").value(40003))
			.andExpect(jsonPath("$.message").value("分页参数不合法"))
	}

	@Test
	fun listUsersRejectsUserRole(): Unit {
		mockMvc.perform(
			get("/api/admin/users")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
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
			name = "category_${System.nanoTime()}",
			sortOrder = 10,
			now = now,
		)
		productCategoryMapper.insert(entity)
		return requireNotNull(entity.id)
	}

	private fun insertProduct(sellerId: Long, categoryId: Long, status: ProductStatus): Long {
		val now = LocalDateTime.now()
		val product = ProductEntity.newProduct(
			sellerId = sellerId,
			categoryId = categoryId,
			title = "商品_${System.nanoTime()}",
			description = "教材保存良好，支持校内面交。",
			price = BigDecimal("35.00"),
			status = status,
			now = now,
		)
		productMapper.insert(product)
		return requireNotNull(product.id)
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
		private const val OTHER_USER_ID: Long = 1002
	}
}
