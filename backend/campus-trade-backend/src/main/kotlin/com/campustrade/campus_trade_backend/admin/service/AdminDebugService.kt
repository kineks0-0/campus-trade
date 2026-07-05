package com.campustrade.campus_trade_backend.admin.service

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
import com.campustrade.campus_trade_backend.admin.vo.DebugSeedResponse
import com.campustrade.campus_trade_backend.admin.vo.DebugStatusResponse
import com.campustrade.campus_trade_backend.category.entity.ProductCategoryEntity
import com.campustrade.campus_trade_backend.category.mapper.ProductCategoryMapper
import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.config.DebugProperties
import com.campustrade.campus_trade_backend.product.entity.ProductEntity
import com.campustrade.campus_trade_backend.product.entity.ProductImageEntity
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import com.campustrade.campus_trade_backend.product.mapper.ProductImageMapper
import com.campustrade.campus_trade_backend.product.mapper.ProductMapper
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import com.campustrade.campus_trade_backend.user.entity.UserEntity
import com.campustrade.campus_trade_backend.user.enums.UserRole
import com.campustrade.campus_trade_backend.user.mapper.UserMapper
import com.campustrade.campus_trade_backend.user.repository.UserRepository
import java.math.BigDecimal
import java.time.LocalDateTime
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AdminDebugService(
	private val debugProperties: DebugProperties,
	private val userRepository: UserRepository,
	private val userMapper: UserMapper,
	private val productCategoryMapper: ProductCategoryMapper,
	private val productMapper: ProductMapper,
	private val productImageMapper: ProductImageMapper,
	private val passwordEncoder: PasswordEncoder,
) {
	@Transactional
	fun ensureDebugAdmin(): Boolean {
		if (!debugProperties.enabled) {
			return false
		}

		val username = requiredDebugValue(debugProperties.admin.username, "campus-trade.debug.admin.username")
		if (userRepository.findByUsername(username) != null) {
			return false
		}

		val now = LocalDateTime.now()
		userRepository.saveNew(
			username = username,
			passwordHash = encodePassword(debugProperties.admin.password),
			nickname = requiredDebugValue(debugProperties.admin.nickname, "campus-trade.debug.admin.nickname"),
			role = UserRole.ADMIN,
			now = now,
		)
		return true
	}

	@Transactional(readOnly = true)
	fun getStatus(principal: AuthenticatedUserPrincipal?): DebugStatusResponse {
		requireAdmin(principal)
		if (!debugProperties.enabled) {
			return DebugStatusResponse(
				enabled = false,
				adminUsername = null,
				demoCategoryCount = 0,
				demoUserCount = 0,
				demoProductCount = 0,
			)
		}

		return currentStatus()
	}

	@Transactional
	fun seedDemoData(principal: AuthenticatedUserPrincipal?): DebugSeedResponse {
		requireAdmin(principal)
		if (!debugProperties.enabled) {
			throw BusinessException(ErrorCode.DEBUG_TOOL_DISABLED)
		}

		val createdCategories = ensureDemoCategories()
		val createdUsers = ensureDemoUsers()
		val createdProducts = ensureDemoProducts()

		return DebugSeedResponse(
			createdCategoryCount = createdCategories,
			createdUserCount = createdUsers,
			createdProductCount = createdProducts,
			status = currentStatus(),
		)
	}

	private fun currentStatus(): DebugStatusResponse {
		return DebugStatusResponse(
			enabled = true,
			adminUsername = requiredDebugValue(debugProperties.admin.username, "campus-trade.debug.admin.username"),
			demoCategoryCount = countDemoCategories(),
			demoUserCount = countDemoUsers(),
			demoProductCount = countDemoProducts(),
		)
	}

	private fun ensureDemoCategories(): Int {
		val now = LocalDateTime.now()
		return DEMO_CATEGORIES.count { seed ->
			val existing = findCategoryByName(seed.name)
			if (existing == null) {
				productCategoryMapper.insert(
					ProductCategoryEntity.newCategory(
						name = seed.name,
						sortOrder = seed.sortOrder,
						now = now,
					),
				)
				true
			} else {
				false
			}
		}
	}

	private fun ensureDemoUsers(): Int {
		val now = LocalDateTime.now()
		return DEMO_USERS.count { seed ->
			if (userRepository.findByUsername(seed.username) == null) {
				userRepository.saveNew(
					username = seed.username,
					passwordHash = encodePassword(debugProperties.admin.password),
					nickname = seed.nickname,
					role = UserRole.USER,
					now = now,
				)
				true
			} else {
				false
			}
		}
	}

	private fun ensureDemoProducts(): Int {
		val seller = userRepository.findByUsername(DEMO_SELLER_USERNAME)
			?: throw IllegalStateException("Demo seller should exist before seeding products")
		val category = findCategoryByName(DEMO_DIGITAL_CATEGORY)
			?: throw IllegalStateException("Demo category should exist before seeding products")
		val now = LocalDateTime.now()

		return DEMO_PRODUCTS.count { seed ->
			val existing = findDemoProduct(seed.title, seller.id)
			if (existing == null) {
				val product = ProductEntity.newProduct(
					sellerId = seller.id,
					categoryId = requireNotNull(category.id),
					title = seed.title,
					description = seed.description,
					price = seed.price,
					status = seed.status,
					now = now,
				)
				productMapper.insert(product)
				productImageMapper.insert(
					ProductImageEntity.newImage(
						productId = requireNotNull(product.id),
						imageUrl = seed.imageUrl,
						sortOrder = 0,
						now = now,
					),
				)
				true
			} else {
				false
			}
		}
	}

	private fun findCategoryByName(name: String): ProductCategoryEntity? {
		return productCategoryMapper.selectOne(
			QueryWrapper<ProductCategoryEntity>()
				.eq(CategoryColumns.NAME, name)
				.last("LIMIT 1"),
		)
	}

	private fun findDemoProduct(title: String, sellerId: Long): ProductEntity? {
		return productMapper.selectOne(
			QueryWrapper<ProductEntity>()
				.eq(ProductColumns.TITLE, title)
				.eq(ProductColumns.SELLER_ID, sellerId)
				.last("LIMIT 1"),
		)
	}

	private fun countDemoCategories(): Long {
		return productCategoryMapper.selectCount(
			QueryWrapper<ProductCategoryEntity>()
				.`in`(CategoryColumns.NAME, DEMO_CATEGORIES.map(DemoCategorySeed::name)),
		)
	}

	private fun countDemoUsers(): Long {
		return userMapper.selectCount(
			QueryWrapper<UserEntity>()
				.`in`(UserColumns.USERNAME, DEMO_USERS.map(DemoUserSeed::username)),
		)
	}

	private fun countDemoProducts(): Long {
		return productMapper.selectCount(
			QueryWrapper<ProductEntity>()
				.`in`(ProductColumns.TITLE, DEMO_PRODUCTS.map(DemoProductSeed::title)),
		)
	}

	private fun encodePassword(password: String): String {
		return passwordEncoder.encode(requiredDebugValue(password, "campus-trade.debug.admin.password"))
			?: throw IllegalStateException("Password encoder returned null")
	}

	private fun requiredDebugValue(value: String, propertyName: String): String {
		val trimmedValue = value.trim()
		check(trimmedValue.isNotEmpty()) { "$propertyName must not be blank" }
		return trimmedValue
	}

	private fun requireAdmin(principal: AuthenticatedUserPrincipal?): AuthenticatedUserPrincipal {
		if (principal == null) {
			throw BusinessException(ErrorCode.UNAUTHENTICATED)
		}
		if (principal.role != UserRole.ADMIN) {
			throw BusinessException(ErrorCode.USER_ROLE_OPERATION_NOT_ALLOWED)
		}

		return principal
	}

	private data class DemoCategorySeed(
		val name: String,
		val sortOrder: Int,
	)

	private data class DemoUserSeed(
		val username: String,
		val nickname: String,
	)

	private data class DemoProductSeed(
		val title: String,
		val description: String,
		val price: BigDecimal,
		val status: ProductStatus,
		val imageUrl: String,
	)

	private companion object {
		private const val DEMO_SELLER_USERNAME: String = "demo_seller"
		private const val DEMO_DIGITAL_CATEGORY: String = "数码电子"
		private val DEMO_CATEGORIES = listOf(
			DemoCategorySeed(name = DEMO_DIGITAL_CATEGORY, sortOrder = 10),
			DemoCategorySeed(name = "教材书籍", sortOrder = 20),
			DemoCategorySeed(name = "生活用品", sortOrder = 30),
		)
		private val DEMO_USERS = listOf(
			DemoUserSeed(username = DEMO_SELLER_USERNAME, nickname = "演示卖家"),
			DemoUserSeed(username = "demo_buyer", nickname = "演示买家"),
		)
		private val DEMO_PRODUCTS = listOf(
			DemoProductSeed(
				title = "演示待审核手机",
				description = "本商品用于管理员审核流程演示，成色良好，支持校内面交。",
				price = BigDecimal("1299.00"),
				status = ProductStatus.PENDING_REVIEW,
				imageUrl = "/uploads/products/demo-phone.webp",
			),
			DemoProductSeed(
				title = "演示已上架教材",
				description = "本商品用于浏览、收藏、留言和交易预约流程演示。",
				price = BigDecimal("35.00"),
				status = ProductStatus.ON_SHELF,
				imageUrl = "/uploads/products/demo-book.webp",
			),
		)
	}
}

private object CategoryColumns {
	const val NAME: String = "name"
}

private object UserColumns {
	const val USERNAME: String = "username"
}

private object ProductColumns {
	const val TITLE: String = "title"
	const val SELLER_ID: String = "seller_id"
}
