package com.campustrade.campus_trade_backend.product

import com.campustrade.campus_trade_backend.auth.service.JwtTokenService
import com.campustrade.campus_trade_backend.category.entity.ProductCategoryEntity
import com.campustrade.campus_trade_backend.category.mapper.ProductCategoryMapper
import com.campustrade.campus_trade_backend.product.entity.ProductEntity
import com.campustrade.campus_trade_backend.product.entity.ProductImageEntity
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import com.campustrade.campus_trade_backend.product.mapper.ProductImageMapper
import com.campustrade.campus_trade_backend.product.mapper.ProductMapper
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

@SpringBootTest(
	properties = [
		"spring.datasource.url=jdbc:h2:mem:campus_trade_user_product;MODE=MySQL;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1",
	],
)
@AutoConfigureMockMvc
class UserProductControllerTests {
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
	private lateinit var jwtTokenService: JwtTokenService

	@BeforeEach
	fun cleanProducts(): Unit {
		jdbcTemplate.execute("DELETE FROM platform_settings")
		jdbcTemplate.execute("DELETE FROM product_audit_records")
		jdbcTemplate.execute("DELETE FROM product_images")
		jdbcTemplate.execute("DELETE FROM products")
		jdbcTemplate.execute("DELETE FROM product_categories")
		jdbcTemplate.execute("DELETE FROM users")
	}

	@Test
	fun publishProductCreatesPendingReviewProduct(): Unit {
		val categoryId = insertCategory(enabled = true)
		val title = uniqueTitle("Java")

		mockMvc.perform(
			post("/api/user/products")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content(publishJson(categoryId = categoryId, title = title)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.id").isNumber)
			.andExpect(jsonPath("$.data.status").value("PENDING_REVIEW"))

		mockMvc.perform(
			get("/api/user/products")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID))
				.param("status", "PENDING_REVIEW"),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.total").value(1))
			.andExpect(jsonPath("$.data.records[0].title").value(title))
			.andExpect(jsonPath("$.data.records[0].status").value("PENDING_REVIEW"))
			.andExpect(jsonPath("$.data.records[0].coverImageUrl").value("/uploads/products/test-cover.jpg"))
	}

	@Test
	fun publishProductAutoApprovesWhenPlatformSettingEnabled(): Unit {
		insertUser(id = USER_ID, username = "seller", nickname = "卖家")
		val categoryId = insertCategory(enabled = true)
		val title = uniqueTitle("auto")
		insertAutoApprovalSettings(adminId = ADMIN_ID)

		mockMvc.perform(
			post("/api/user/products")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content(publishJson(categoryId = categoryId, title = title)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.status").value("ON_SHELF"))

		val productId = productIdByTitle(title)
		mockMvc.perform(
			get("/api/products")
				.param("keyword", title)
				.param("page", "1")
				.param("size", "10"),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.total").value(1))
			.andExpect(jsonPath("$.data.records[0].id").value(productId))
			.andExpect(jsonPath("$.data.records[0].title").value(title))
			.andExpect(jsonPath("$.data.records[0].status").value("ON_SHELF"))

		assertEquals("ON_SHELF", productStatus(productId))
		assertEquals(1L, autoApprovalRecordCount(productId = productId, auditorId = ADMIN_ID))
	}

	@Test
	fun publishProductRejectsMissingCategory(): Unit {
		mockMvc.perform(
			post("/api/user/products")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content(publishJson(categoryId = 999999L, title = uniqueTitle("missing"))),
		)
			.andExpect(status().isNotFound)
			.andExpect(jsonPath("$.code").value(42000))
			.andExpect(jsonPath("$.message").value("商品分类不存在"))
	}

	@Test
	fun publishProductRejectsDisabledCategory(): Unit {
		val categoryId = insertCategory(enabled = false)

		mockMvc.perform(
			post("/api/user/products")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content(publishJson(categoryId = categoryId, title = uniqueTitle("disabled"))),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(42001))
			.andExpect(jsonPath("$.message").value("商品分类已禁用"))
	}

	@Test
	fun userProductEndpointsRejectAdminRole(): Unit {
		val categoryId = insertCategory(enabled = true)

		mockMvc.perform(
			post("/api/user/products")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content(publishJson(categoryId = categoryId, title = uniqueTitle("admin"))),
		)
			.andExpect(status().isForbidden)
			.andExpect(jsonPath("$.code").value(40300))
			.andExpect(jsonPath("$.message").value("无权限访问"))
	}

	@Test
	fun listMyProductsFiltersByStatusAndPaginates(): Unit {
		val categoryId = insertCategory(enabled = true)
		val pendingTitle = uniqueTitle("pending")
		insertProduct(
			sellerId = USER_ID,
			categoryId = categoryId,
			title = pendingTitle,
			status = ProductStatus.PENDING_REVIEW,
			imageUrl = "/uploads/products/pending.jpg",
		)
		insertProduct(
			sellerId = USER_ID,
			categoryId = categoryId,
			title = uniqueTitle("onshelf"),
			status = ProductStatus.ON_SHELF,
			imageUrl = "/uploads/products/on-shelf.jpg",
		)
		insertProduct(
			sellerId = OTHER_USER_ID,
			categoryId = categoryId,
			title = uniqueTitle("other"),
			status = ProductStatus.PENDING_REVIEW,
			imageUrl = "/uploads/products/other.jpg",
		)

		mockMvc.perform(
			get("/api/user/products")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID))
				.param("status", "PENDING_REVIEW")
				.param("page", "1")
				.param("size", "10"),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.total").value(1))
			.andExpect(jsonPath("$.data.page").value(1))
			.andExpect(jsonPath("$.data.size").value(10))
			.andExpect(jsonPath("$.data.records.length()").value(1))
			.andExpect(jsonPath("$.data.records[0].title").value(pendingTitle))
			.andExpect(jsonPath("$.data.records[0].coverImageUrl").value("/uploads/products/pending.jpg"))
	}

	@Test
	fun listMyProductsRejectsInvalidPage(): Unit {
		mockMvc.perform(
			get("/api/user/products")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID))
				.param("page", "0"),
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.code").value(40003))
			.andExpect(jsonPath("$.message").value("分页参数不合法"))
	}

	@Test
	fun offShelfOwnOnShelfProduct(): Unit {
		val categoryId = insertCategory(enabled = true)
		val productId = insertProduct(
			sellerId = USER_ID,
			categoryId = categoryId,
			title = uniqueTitle("off"),
			status = ProductStatus.ON_SHELF,
			imageUrl = "/uploads/products/off.jpg",
		)

		mockMvc.perform(
			patch("/api/user/products/$productId/off-shelf")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.id").value(productId))
			.andExpect(jsonPath("$.data.status").value("OFF_SHELF"))
	}

	@Test
	fun offShelfRejectsOthersProduct(): Unit {
		val categoryId = insertCategory(enabled = true)
		val productId = insertProduct(
			sellerId = OTHER_USER_ID,
			categoryId = categoryId,
			title = uniqueTitle("other"),
			status = ProductStatus.ON_SHELF,
			imageUrl = "/uploads/products/other.jpg",
		)

		mockMvc.perform(
			patch("/api/user/products/$productId/off-shelf")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isForbidden)
			.andExpect(jsonPath("$.code").value(43004))
			.andExpect(jsonPath("$.message").value("不能操作他人发布的商品"))
	}

	@Test
	fun offShelfRejectsPendingReviewProduct(): Unit {
		val categoryId = insertCategory(enabled = true)
		val productId = insertProduct(
			sellerId = USER_ID,
			categoryId = categoryId,
			title = uniqueTitle("pending"),
			status = ProductStatus.PENDING_REVIEW,
			imageUrl = "/uploads/products/pending.jpg",
		)

		mockMvc.perform(
			patch("/api/user/products/$productId/off-shelf")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(43003))
			.andExpect(jsonPath("$.message").value("商品状态不允许执行该操作"))
	}

	private fun insertCategory(enabled: Boolean): Long {
		val now = LocalDateTime.now()
		val entity = ProductCategoryEntity.newCategory(
			name = uniqueTitle("category"),
			sortOrder = 10,
			now = now,
		)
		entity.enabled = enabled
		productCategoryMapper.insert(entity)
		return requireNotNull(entity.id)
	}

	private fun insertProduct(
		sellerId: Long,
		categoryId: Long,
		title: String,
		status: ProductStatus,
		imageUrl: String,
	): Long {
		val now = LocalDateTime.now()
		val product = ProductEntity.newProduct(
			sellerId = sellerId,
			categoryId = categoryId,
			title = title,
			description = "保存良好，支持校内面交。",
			price = BigDecimal("35.00"),
			status = status,
			now = now,
		)
		productMapper.insert(product)
		val productId = requireNotNull(product.id)
		val image = ProductImageEntity.newImage(
			productId = productId,
			imageUrl = imageUrl,
			sortOrder = 0,
			now = now,
		)
		productImageMapper.insert(image)
		return productId
	}

	private fun insertUser(id: Long, username: String, nickname: String): Unit {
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
			UserRole.USER.name,
			now,
			now,
		)
	}

	private fun insertAutoApprovalSettings(adminId: Long): Unit {
		val now = LocalDateTime.now()
		jdbcTemplate.update(
			"""
			INSERT INTO platform_settings (
			  id,
			  auto_approve_product_review,
			  product_review_updated_by,
			  created_at,
			  updated_at
			)
			VALUES (1, 1, ?, ?, ?)
			""".trimIndent(),
			adminId,
			now,
			now,
		)
	}

	private fun productIdByTitle(title: String): Long {
		return jdbcTemplate.queryForObject(
			"SELECT id FROM products WHERE title = ?",
			Long::class.java,
			title,
		) ?: error("Product id must exist")
	}

	private fun productStatus(productId: Long): String {
		return jdbcTemplate.queryForObject(
			"SELECT status FROM products WHERE id = ?",
			String::class.java,
			productId,
		) ?: error("Product status must exist")
	}

	private fun autoApprovalRecordCount(productId: Long, auditorId: Long): Long {
		return jdbcTemplate.queryForObject(
			"""
			SELECT COUNT(*)
			FROM product_audit_records
			WHERE product_id = ?
			  AND auditor_id = ?
			  AND action_type = 'APPROVE'
			  AND from_status = 'PENDING_REVIEW'
			  AND to_status = 'ON_SHELF'
			  AND reason = '自动通过商品审批'
			""".trimIndent(),
			Long::class.java,
			productId,
			auditorId,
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

	private fun publishJson(categoryId: Long, title: String): String {
		return """
			{
			  "categoryId": $categoryId,
			  "title": "$title",
			  "description": "教材保存良好，支持校内面交。",
			  "price": 35.00,
			  "imageUrls": [
			    "/uploads/products/test-cover.jpg",
			    "/uploads/products/test-detail.jpg"
			  ]
			}
			""".trimIndent()
	}

	private fun uniqueTitle(prefix: String): String {
		return "${prefix}_${System.nanoTime()}"
	}

	private companion object {
		private const val USER_ID: Long = 1001
		private const val OTHER_USER_ID: Long = 1002
		private const val ADMIN_ID: Long = 9001
	}
}
