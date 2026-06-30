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
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class AdminProductControllerTests {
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
		jdbcTemplate.execute("DELETE FROM product_audit_records")
		jdbcTemplate.execute("DELETE FROM product_images")
		jdbcTemplate.execute("DELETE FROM products")
		jdbcTemplate.execute("DELETE FROM product_categories")
		jdbcTemplate.execute("DELETE FROM users")
		insertUser(id = SELLER_ID, username = "seller", nickname = "卖家", role = UserRole.USER)
		insertUser(id = OTHER_SELLER_ID, username = "other_seller", nickname = "其他卖家", role = UserRole.USER)
		insertUser(id = ADMIN_ID, username = "admin", nickname = "管理员", role = UserRole.ADMIN)
		insertUser(id = USER_ID, username = "user", nickname = "普通用户", role = UserRole.USER)
	}

	@Test
	fun listPendingReviewProductsOnlyReturnsPendingProducts(): Unit {
		val categoryId = insertCategory()
		val pendingProductId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = categoryId,
			title = uniqueTitle("pending"),
			status = ProductStatus.PENDING_REVIEW,
			imageUrl = "/uploads/products/pending.jpg",
		)
		insertProduct(
			sellerId = OTHER_SELLER_ID,
			categoryId = categoryId,
			title = uniqueTitle("on_shelf"),
			status = ProductStatus.ON_SHELF,
			imageUrl = "/uploads/products/on-shelf.jpg",
		)

		mockMvc.perform(
			get("/api/admin/products/pending-review")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.param("page", "1")
				.param("size", "10"),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.total").value(1))
			.andExpect(jsonPath("$.data.records[0].id").value(pendingProductId))
			.andExpect(jsonPath("$.data.records[0].sellerId").value(SELLER_ID))
			.andExpect(jsonPath("$.data.records[0].sellerNickname").value("卖家"))
			.andExpect(jsonPath("$.data.records[0].status").value("PENDING_REVIEW"))
	}

	@Test
	fun adminProductEndpointsRejectUserRole(): Unit {
		mockMvc.perform(
			get("/api/admin/products/pending-review")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isForbidden)
			.andExpect(jsonPath("$.code").value(40300))
			.andExpect(jsonPath("$.message").value("无权限访问"))
	}

	@Test
	fun adminProductDetailAllowsNonOnShelfStatuses(): Unit {
		val categoryId = insertCategory()
		val rejectedProductId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = categoryId,
			title = uniqueTitle("rejected"),
			status = ProductStatus.REJECTED,
			imageUrl = "/uploads/products/rejected.jpg",
		)
		val offShelfProductId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = categoryId,
			title = uniqueTitle("off_shelf"),
			status = ProductStatus.OFF_SHELF,
			imageUrl = "/uploads/products/off-shelf.jpg",
		)
		val pendingProductId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = categoryId,
			title = uniqueTitle("pending"),
			status = ProductStatus.PENDING_REVIEW,
			imageUrl = "/uploads/products/pending.jpg",
		)

		expectAdminDetailStatus(productId = rejectedProductId, status = "REJECTED")
		expectAdminDetailStatus(productId = offShelfProductId, status = "OFF_SHELF")
		mockMvc.perform(
			get("/api/admin/products/$pendingProductId")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.status").value("PENDING_REVIEW"))
			.andExpect(jsonPath("$.data.sellerNickname").value("卖家"))
			.andExpect(jsonPath("$.data.categoryName").isString)
			.andExpect(jsonPath("$.data.imageUrls[0]").value("/uploads/products/pending.jpg"))
	}

	@Test
	fun approvePendingProductWritesAuditRecord(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(),
			title = uniqueTitle("approve"),
			status = ProductStatus.PENDING_REVIEW,
			imageUrl = "/uploads/products/approve.jpg",
		)

		mockMvc.perform(
			patch("/api/admin/products/$productId/approve")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.id").value(productId))
			.andExpect(jsonPath("$.data.status").value("ON_SHELF"))

		assertEquals("ON_SHELF", productStatus(productId))
		assertAuditRecord(
			productId = productId,
			actionType = "APPROVE",
			fromStatus = "PENDING_REVIEW",
			toStatus = "ON_SHELF",
			reason = null,
		)
	}

	@Test
	fun rejectPendingProductWritesAuditRecord(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(),
			title = uniqueTitle("reject"),
			status = ProductStatus.PENDING_REVIEW,
			imageUrl = "/uploads/products/reject.jpg",
		)

		mockMvc.perform(
			patch("/api/admin/products/$productId/reject")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"reason":" 图片不清晰，请重新上传。 "}"""),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.id").value(productId))
			.andExpect(jsonPath("$.data.status").value("REJECTED"))

		assertEquals("REJECTED", productStatus(productId))
		assertAuditRecord(
			productId = productId,
			actionType = "REJECT",
			fromStatus = "PENDING_REVIEW",
			toStatus = "REJECTED",
			reason = "图片不清晰，请重新上传。",
		)
	}

	@Test
	fun rejectProductRequiresReason(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(),
			title = uniqueTitle("reject_blank"),
			status = ProductStatus.PENDING_REVIEW,
			imageUrl = "/uploads/products/reject-blank.jpg",
		)

		mockMvc.perform(
			patch("/api/admin/products/$productId/reject")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"reason":"   "}"""),
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.code").value(47000))
			.andExpect(jsonPath("$.message").value("驳回原因不能为空"))
	}

	@Test
	fun approveAndRejectRequirePendingReviewProduct(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(),
			title = uniqueTitle("not_pending"),
			status = ProductStatus.ON_SHELF,
			imageUrl = "/uploads/products/not-pending.jpg",
		)

		mockMvc.perform(
			patch("/api/admin/products/$productId/approve")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID)),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(43002))
			.andExpect(jsonPath("$.message").value("商品不是待审核状态"))

		mockMvc.perform(
			patch("/api/admin/products/$productId/reject")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"reason":"不通过"}"""),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(43002))
			.andExpect(jsonPath("$.message").value("商品不是待审核状态"))
	}

	@Test
	fun adminOffShelfOnShelfProductWritesAuditRecord(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(),
			title = uniqueTitle("off_shelf_admin"),
			status = ProductStatus.ON_SHELF,
			imageUrl = "/uploads/products/off-shelf-admin.jpg",
		)

		mockMvc.perform(
			patch("/api/admin/products/$productId/off-shelf")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"reason":"商品内容违反平台规则。"}"""),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.id").value(productId))
			.andExpect(jsonPath("$.data.status").value("OFF_SHELF"))

		assertEquals("OFF_SHELF", productStatus(productId))
		assertAuditRecord(
			productId = productId,
			actionType = "OFF_SHELF",
			fromStatus = "ON_SHELF",
			toStatus = "OFF_SHELF",
			reason = "商品内容违反平台规则。",
		)
	}

	@Test
	fun adminOffShelfRequiresReason(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(),
			title = uniqueTitle("off_shelf_blank"),
			status = ProductStatus.ON_SHELF,
			imageUrl = "/uploads/products/off-shelf-blank.jpg",
		)

		mockMvc.perform(
			patch("/api/admin/products/$productId/off-shelf")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"reason":"   "}"""),
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.code").value(47001))
			.andExpect(jsonPath("$.message").value("下架原因不能为空"))
	}

	@Test
	fun adminOffShelfRequiresOnShelfProduct(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(),
			title = uniqueTitle("off_shelf_pending"),
			status = ProductStatus.PENDING_REVIEW,
			imageUrl = "/uploads/products/off-shelf-pending.jpg",
		)

		mockMvc.perform(
			patch("/api/admin/products/$productId/off-shelf")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID))
				.contentType(MediaType.APPLICATION_JSON)
				.content("""{"reason":"商品内容违反平台规则。"}"""),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(43003))
			.andExpect(jsonPath("$.message").value("商品状态不允许执行该操作"))
	}

	private fun expectAdminDetailStatus(productId: Long, status: String): Unit {
		mockMvc.perform(
			get("/api/admin/products/$productId")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.status").value(status))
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
			name = uniqueTitle("category"),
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
			description = "保存良好，支持校内面交。",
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

	private fun productStatus(productId: Long): String {
		return jdbcTemplate.queryForObject(
			"SELECT status FROM products WHERE id = ?",
			String::class.java,
			productId,
		) ?: error("Product status must exist")
	}

	private fun assertAuditRecord(
		productId: Long,
		actionType: String,
		fromStatus: String,
		toStatus: String,
		reason: String?,
	): Unit {
		val rows = jdbcTemplate.queryForList(
			"SELECT * FROM product_audit_records WHERE product_id = ?",
			productId,
		)
		assertEquals(1, rows.size)
		val row = rows.first()
		assertEquals(ADMIN_ID, (row["AUDITOR_ID"] as Number).toLong())
		assertEquals(actionType, row["ACTION_TYPE"])
		assertEquals(fromStatus, row["FROM_STATUS"])
		assertEquals(toStatus, row["TO_STATUS"])
		assertEquals(reason, row["REASON"])
	}

	private fun uniqueTitle(prefix: String): String {
		return "${prefix}_${System.nanoTime()}"
	}

	private companion object {
		private const val SELLER_ID: Long = 1001
		private const val OTHER_SELLER_ID: Long = 1002
		private const val USER_ID: Long = 1003
		private const val ADMIN_ID: Long = 9001
	}
}
