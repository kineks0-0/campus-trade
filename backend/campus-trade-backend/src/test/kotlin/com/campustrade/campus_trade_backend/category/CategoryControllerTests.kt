package com.campustrade.campus_trade_backend.category

import com.campustrade.campus_trade_backend.auth.service.JwtTokenService
import com.campustrade.campus_trade_backend.category.entity.ProductCategoryEntity
import com.campustrade.campus_trade_backend.category.mapper.ProductCategoryMapper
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class CategoryControllerTests {
	@Autowired
	private lateinit var mockMvc: MockMvc

	@Autowired
	private lateinit var productCategoryMapper: ProductCategoryMapper

	@Autowired
	private lateinit var jdbcTemplate: JdbcTemplate

	@Autowired
	private lateinit var jwtTokenService: JwtTokenService

	@BeforeEach
	fun cleanCategories(): Unit {
		jdbcTemplate.execute("DELETE FROM product_categories")
	}

	@Test
	fun listEnabledCategoriesReturnsOnlyEnabledCategories(): Unit {
		val firstName = uniqueName("book")
		val secondName = uniqueName("daily")
		val disabledName = uniqueName("disabled")
		insertCategory(name = secondName, sortOrder = 20, enabled = true)
		insertCategory(name = disabledName, sortOrder = 0, enabled = false)
		insertCategory(name = firstName, sortOrder = 10, enabled = true)

		mockMvc.perform(get("/api/categories"))
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.length()").value(2))
			.andExpect(jsonPath("$.data[0].name").value(firstName))
			.andExpect(jsonPath("$.data[0].enabled").value(true))
			.andExpect(jsonPath("$.data[1].name").value(secondName))
	}

	@Test
	fun adminCategoryListRequiresAdminRole(): Unit {
		mockMvc.perform(get("/api/admin/categories"))
			.andExpect(status().isUnauthorized)
			.andExpect(jsonPath("$.code").value(40100))

		mockMvc.perform(
			get("/api/admin/categories")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER)),
		)
			.andExpect(status().isForbidden)
			.andExpect(jsonPath("$.code").value(40300))
	}

	@Test
	fun adminCategoryListReturnsAllCategories(): Unit {
		val enabledName = uniqueName("enabled")
		val disabledName = uniqueName("disabled")
		insertCategory(name = disabledName, sortOrder = 20, enabled = false)
		insertCategory(name = enabledName, sortOrder = 10, enabled = true)

		mockMvc.perform(
			get("/api/admin/categories")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.length()").value(2))
			.andExpect(jsonPath("$.data[0].name").value(enabledName))
			.andExpect(jsonPath("$.data[0].enabled").value(true))
			.andExpect(jsonPath("$.data[0].createdAt").isString)
			.andExpect(jsonPath("$.data[0].updatedAt").isString)
			.andExpect(jsonPath("$.data[1].name").value(disabledName))
			.andExpect(jsonPath("$.data[1].enabled").value(false))
	}

	@Test
	fun createCategoryCreatesEnabledCategory(): Unit {
		val name = uniqueName("create")

		mockMvc.perform(
			post("/api/admin/categories")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN))
				.contentType(MediaType.APPLICATION_JSON)
				.content(saveJson(name = name, sortOrder = 30)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.id").isNumber)

		mockMvc.perform(get("/api/categories"))
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.length()").value(1))
			.andExpect(jsonPath("$.data[0].name").value(name))
			.andExpect(jsonPath("$.data[0].sortOrder").value(30))
			.andExpect(jsonPath("$.data[0].enabled").value(true))
	}

	@Test
	fun createCategoryRejectsDuplicateName(): Unit {
		val name = uniqueName("duplicate")
		insertCategory(name = name, sortOrder = 10, enabled = true)

		mockMvc.perform(
			post("/api/admin/categories")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN))
				.contentType(MediaType.APPLICATION_JSON)
				.content(saveJson(name = name, sortOrder = 20)),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(42002))
			.andExpect(jsonPath("$.message").value("商品分类名称已存在"))
	}

	@Test
	fun updateCategoryChangesNameAndSortOrder(): Unit {
		val categoryId = insertCategory(name = uniqueName("old"), sortOrder = 10, enabled = true)
		val updatedName = uniqueName("updated")

		mockMvc.perform(
			put("/api/admin/categories/$categoryId")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN))
				.contentType(MediaType.APPLICATION_JSON)
				.content(saveJson(name = updatedName, sortOrder = 5)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.id").value(categoryId))

		mockMvc.perform(get("/api/categories"))
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data[0].name").value(updatedName))
			.andExpect(jsonPath("$.data[0].sortOrder").value(5))
	}

	@Test
	fun updateCategoryRejectsDuplicateName(): Unit {
		val firstId = insertCategory(name = uniqueName("first"), sortOrder = 10, enabled = true)
		val secondName = uniqueName("second")
		insertCategory(name = secondName, sortOrder = 20, enabled = true)

		mockMvc.perform(
			put("/api/admin/categories/$firstId")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN))
				.contentType(MediaType.APPLICATION_JSON)
				.content(saveJson(name = secondName, sortOrder = 30)),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(42002))
	}

	@Test
	fun updateCategoryEnabledChangesVisibility(): Unit {
		val categoryId = insertCategory(name = uniqueName("toggle"), sortOrder = 10, enabled = true)

		mockMvc.perform(
			patch("/api/admin/categories/$categoryId/enabled")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN))
				.contentType(MediaType.APPLICATION_JSON)
				.content(
					"""
					{
					  "enabled": false
					}
					""".trimIndent(),
				),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.id").value(categoryId))
			.andExpect(jsonPath("$.data.enabled").value(false))

		mockMvc.perform(get("/api/categories"))
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.data.length()").value(0))
	}

	@Test
	fun updateMissingCategoryReturnsNotFound(): Unit {
		mockMvc.perform(
			patch("/api/admin/categories/999999/enabled")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN))
				.contentType(MediaType.APPLICATION_JSON)
				.content(
					"""
					{
					  "enabled": false
					}
					""".trimIndent(),
				),
		)
			.andExpect(status().isNotFound)
			.andExpect(jsonPath("$.code").value(42000))
			.andExpect(jsonPath("$.message").value("商品分类不存在"))
	}

	private fun insertCategory(name: String, sortOrder: Int, enabled: Boolean): Long {
		val now = LocalDateTime.now()
		val entity = ProductCategoryEntity.newCategory(
			name = name,
			sortOrder = sortOrder,
			now = now,
		)
		entity.enabled = enabled
		productCategoryMapper.insert(entity)
		return requireNotNull(entity.id)
	}

	private fun bearerToken(role: UserRole): String {
		return "Bearer ${jwtTokenService.generateToken(testUser(role))}"
	}

	private fun testUser(role: UserRole): UserAccount {
		return UserAccount(
			id = if (role == UserRole.ADMIN) 9001L else 9002L,
			username = role.name.lowercase(),
			passwordHash = "unused",
			nickname = role.name,
			role = role,
			createdAt = LocalDateTime.now(),
			updatedAt = LocalDateTime.now(),
		)
	}

	private fun saveJson(name: String, sortOrder: Int): String {
		return """
			{
			  "name": "$name",
			  "sortOrder": $sortOrder
			}
			""".trimIndent()
	}

	private fun uniqueName(prefix: String): String {
		return "${prefix}_${System.nanoTime()}"
	}
}
