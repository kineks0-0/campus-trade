package com.campustrade.campus_trade_backend.product

import com.campustrade.campus_trade_backend.category.entity.ProductCategoryEntity
import com.campustrade.campus_trade_backend.category.mapper.ProductCategoryMapper
import com.campustrade.campus_trade_backend.product.entity.ProductEntity
import com.campustrade.campus_trade_backend.product.entity.ProductImageEntity
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import com.campustrade.campus_trade_backend.product.mapper.ProductImageMapper
import com.campustrade.campus_trade_backend.product.mapper.ProductMapper
import com.campustrade.campus_trade_backend.user.enums.UserRole
import java.math.BigDecimal
import java.time.LocalDateTime
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class PublicProductControllerTests {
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

	@BeforeEach
	fun cleanProducts(): Unit {
		jdbcTemplate.execute("DELETE FROM product_audit_records")
		jdbcTemplate.execute("DELETE FROM product_images")
		jdbcTemplate.execute("DELETE FROM products")
		jdbcTemplate.execute("DELETE FROM product_categories")
		jdbcTemplate.execute("DELETE FROM users")
		insertUser(id = SELLER_ID, username = "seller", nickname = "张三", role = UserRole.USER)
		insertUser(id = OTHER_SELLER_ID, username = "other_seller", nickname = "李四", role = UserRole.USER)
	}

	@Test
	fun listOnShelfProductsFiltersByKeywordCategoryAndPriceWithoutAuthentication(): Unit {
		val bookCategoryName = uniqueName("教材")
		val bookCategoryId = insertCategory(name = bookCategoryName)
		val digitalCategoryId = insertCategory(name = uniqueName("数码"))
		val expectedProductId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = bookCategoryId,
			title = uniqueName("Java 编程思想"),
			price = BigDecimal("35.00"),
			status = ProductStatus.ON_SHELF,
			imageUrls = listOf("/uploads/products/java-cover.jpg"),
		)
		insertProduct(
			sellerId = SELLER_ID,
			categoryId = bookCategoryId,
			title = uniqueName("高等数学"),
			price = BigDecimal("30.00"),
			status = ProductStatus.ON_SHELF,
			imageUrls = listOf("/uploads/products/math-cover.jpg"),
		)
		insertProduct(
			sellerId = OTHER_SELLER_ID,
			categoryId = digitalCategoryId,
			title = uniqueName("Java 机械键盘"),
			price = BigDecimal("120.00"),
			status = ProductStatus.ON_SHELF,
			imageUrls = listOf("/uploads/products/keyboard-cover.jpg"),
		)
		insertProduct(
			sellerId = SELLER_ID,
			categoryId = bookCategoryId,
			title = uniqueName("Java 待审教材"),
			price = BigDecimal("35.00"),
			status = ProductStatus.PENDING_REVIEW,
			imageUrls = listOf("/uploads/products/pending-cover.jpg"),
		)

		mockMvc.perform(
			get("/api/products")
				.param("keyword", "Java")
				.param("categoryId", bookCategoryId.toString())
				.param("minPrice", "30.00")
				.param("maxPrice", "40.00")
				.param("page", "1")
				.param("size", "10"),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.total").value(1))
			.andExpect(jsonPath("$.data.page").value(1))
			.andExpect(jsonPath("$.data.size").value(10))
			.andExpect(jsonPath("$.data.pages").value(1))
			.andExpect(jsonPath("$.data.records[0].id").value(expectedProductId))
			.andExpect(jsonPath("$.data.records[0].categoryId").value(bookCategoryId))
			.andExpect(jsonPath("$.data.records[0].categoryName").value(bookCategoryName))
			.andExpect(jsonPath("$.data.records[0].coverImageUrl").value("/uploads/products/java-cover.jpg"))
			.andExpect(jsonPath("$.data.records[0].sellerNickname").value("张三"))
			.andExpect(jsonPath("$.data.records[0].status").value("ON_SHELF"))
	}

	@Test
	fun getOnShelfProductDetailReturnsImagesAndMetadataWithoutAuthentication(): Unit {
		val categoryName = uniqueName("教材")
		val categoryId = insertCategory(name = categoryName)
		val productTitle = uniqueName("算法导论")
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = categoryId,
			title = productTitle,
			price = BigDecimal("68.00"),
			status = ProductStatus.ON_SHELF,
			imageUrls = listOf(
				"/uploads/products/detail-cover.jpg",
				"/uploads/products/detail-second.jpg",
			),
		)

		mockMvc.perform(get("/api/products/$productId"))
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.id").value(productId))
			.andExpect(jsonPath("$.data.sellerId").value(SELLER_ID))
			.andExpect(jsonPath("$.data.sellerNickname").value("张三"))
			.andExpect(jsonPath("$.data.categoryId").value(categoryId))
			.andExpect(jsonPath("$.data.categoryName").value(categoryName))
			.andExpect(jsonPath("$.data.title").value(productTitle))
			.andExpect(jsonPath("$.data.description").value("教材保存良好，支持校内面交。"))
			.andExpect(jsonPath("$.data.status").value("ON_SHELF"))
			.andExpect(jsonPath("$.data.imageUrls[0]").value("/uploads/products/detail-cover.jpg"))
			.andExpect(jsonPath("$.data.imageUrls[1]").value("/uploads/products/detail-second.jpg"))
			.andExpect(jsonPath("$.data.createdAt").isString)
			.andExpect(jsonPath("$.data.updatedAt").isString)
	}

	@Test
	fun getOnShelfProductDetailRejectsNonOnShelfProduct(): Unit {
		val productId = insertProduct(
			sellerId = SELLER_ID,
			categoryId = insertCategory(name = uniqueName("教材")),
			title = uniqueName("待审商品"),
			price = BigDecimal("35.00"),
			status = ProductStatus.PENDING_REVIEW,
			imageUrls = listOf("/uploads/products/pending.jpg"),
		)

		mockMvc.perform(get("/api/products/$productId"))
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(43001))
			.andExpect(jsonPath("$.message").value("商品未上架"))
	}

	@Test
	fun getOnShelfProductDetailRejectsMissingProduct(): Unit {
		mockMvc.perform(get("/api/products/999999"))
			.andExpect(status().isNotFound)
			.andExpect(jsonPath("$.code").value(43000))
			.andExpect(jsonPath("$.message").value("商品不存在"))
	}

	@Test
	fun listOnShelfProductsRejectsInvalidPage(): Unit {
		mockMvc.perform(
			get("/api/products")
				.param("page", "0"),
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.code").value(40003))
			.andExpect(jsonPath("$.message").value("分页参数不合法"))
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

	private fun insertCategory(name: String): Long {
		val now = LocalDateTime.now()
		val entity = ProductCategoryEntity.newCategory(
			name = name,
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
		price: BigDecimal,
		status: ProductStatus,
		imageUrls: List<String>,
	): Long {
		val now = LocalDateTime.now()
		val product = ProductEntity.newProduct(
			sellerId = sellerId,
			categoryId = categoryId,
			title = title,
			description = "教材保存良好，支持校内面交。",
			price = price,
			status = status,
			now = now,
		)
		productMapper.insert(product)
		val productId = requireNotNull(product.id)
		imageUrls.forEachIndexed { index, imageUrl ->
			productImageMapper.insert(
				ProductImageEntity.newImage(
					productId = productId,
					imageUrl = imageUrl,
					sortOrder = index,
					now = now,
				),
			)
		}
		return productId
	}

	private fun uniqueName(prefix: String): String {
		return "${prefix}_${System.nanoTime()}"
	}

	private companion object {
		private const val SELLER_ID: Long = 1001
		private const val OTHER_SELLER_ID: Long = 1002
	}
}
