package com.campustrade.campus_trade_backend.favorite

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
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpHeaders
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class FavoriteControllerTests {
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
	fun cleanData(): Unit {
		jdbcTemplate.execute("DELETE FROM product_messages")
		jdbcTemplate.execute("DELETE FROM favorites")
		jdbcTemplate.execute("DELETE FROM product_audit_records")
		jdbcTemplate.execute("DELETE FROM product_images")
		jdbcTemplate.execute("DELETE FROM products")
		jdbcTemplate.execute("DELETE FROM product_categories")
		jdbcTemplate.execute("DELETE FROM users")
		insertUser(id = USER_ID, username = "user", nickname = "普通用户", role = UserRole.USER)
		insertUser(id = SELLER_ID, username = "seller", nickname = "卖家", role = UserRole.USER)
		insertUser(id = ADMIN_ID, username = "admin", nickname = "管理员", role = UserRole.ADMIN)
	}

	@Test
	fun addFavoriteCreatesFavoriteAndListMyFavorites(): Unit {
		val productTitle = uniqueName("Java 编程思想")
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(),
			title = productTitle,
			status = ProductStatus.ON_SHELF,
			imageUrl = "/uploads/products/favorite-cover.jpg",
		)

		mockMvc.perform(
			post("/api/user/favorites/$productId")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.productId").value(productId))
			.andExpect(jsonPath("$.data.favorited").value(true))

		mockMvc.perform(
			get("/api/user/favorites")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID))
				.param("page", "1")
				.param("size", "10"),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.total").value(1))
			.andExpect(jsonPath("$.data.records[0].productId").value(productId))
			.andExpect(jsonPath("$.data.records[0].title").value(productTitle))
			.andExpect(jsonPath("$.data.records[0].status").value("ON_SHELF"))
			.andExpect(jsonPath("$.data.records[0].coverImageUrl").value("/uploads/products/favorite-cover.jpg"))
			.andExpect(jsonPath("$.data.records[0].createdAt").isString)
	}

	@Test
	fun addFavoriteRejectsDuplicateProduct(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(),
			title = uniqueName("重复收藏"),
			status = ProductStatus.ON_SHELF,
			imageUrl = "/uploads/products/duplicate.jpg",
		)

		mockMvc.perform(
			post("/api/user/favorites/$productId")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isOk)

		mockMvc.perform(
			post("/api/user/favorites/$productId")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(44001))
			.andExpect(jsonPath("$.message").value("商品已收藏"))
	}

	@Test
	fun addFavoriteRejectsNonOnShelfProduct(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(),
			title = uniqueName("待审核商品"),
			status = ProductStatus.PENDING_REVIEW,
			imageUrl = "/uploads/products/pending.jpg",
		)

		mockMvc.perform(
			post("/api/user/favorites/$productId")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(43001))
			.andExpect(jsonPath("$.message").value("商品未上架"))
	}

	@Test
	fun removeFavoriteDeletesExistingFavorite(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(),
			title = uniqueName("取消收藏"),
			status = ProductStatus.ON_SHELF,
			imageUrl = "/uploads/products/remove.jpg",
		)

		mockMvc.perform(
			post("/api/user/favorites/$productId")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isOk)

		mockMvc.perform(
			delete("/api/user/favorites/$productId")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.productId").value(productId))
			.andExpect(jsonPath("$.data.favorited").value(false))
	}

	@Test
	fun removeFavoriteRejectsMissingFavorite(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(),
			title = uniqueName("不存在收藏"),
			status = ProductStatus.ON_SHELF,
			imageUrl = "/uploads/products/missing.jpg",
		)

		mockMvc.perform(
			delete("/api/user/favorites/$productId")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isNotFound)
			.andExpect(jsonPath("$.code").value(44000))
			.andExpect(jsonPath("$.message").value("收藏记录不存在"))
	}

	@Test
	fun listMyFavoritesRejectsInvalidPage(): Unit {
		mockMvc.perform(
			get("/api/user/favorites")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID))
				.param("page", "0"),
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.code").value(40003))
			.andExpect(jsonPath("$.message").value("分页参数不合法"))
	}

	@Test
	fun favoriteEndpointsRejectAdminRole(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(),
			title = uniqueName("管理员拒绝"),
			status = ProductStatus.ON_SHELF,
			imageUrl = "/uploads/products/admin.jpg",
		)

		mockMvc.perform(
			post("/api/user/favorites/$productId")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID)),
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
				imageUrl = imageUrl,
				sortOrder = 0,
				now = now,
			),
		)
		return productId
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
		private const val SELLER_ID: Long = 1002
		private const val ADMIN_ID: Long = 9001
	}
}
