package com.campustrade.campus_trade_backend.favorite.service

import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.favorite.repository.FavoriteRepository
import com.campustrade.campus_trade_backend.favorite.vo.FavoriteStatusResponse
import com.campustrade.campus_trade_backend.favorite.vo.MyFavoriteProductResponse
import com.campustrade.campus_trade_backend.product.domain.Product
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import com.campustrade.campus_trade_backend.product.repository.ProductImageRepository
import com.campustrade.campus_trade_backend.product.repository.ProductRepository
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import com.campustrade.campus_trade_backend.user.enums.UserRole
import java.time.LocalDateTime
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class FavoriteService(
	private val favoriteRepository: FavoriteRepository,
	private val productRepository: ProductRepository,
	private val productImageRepository: ProductImageRepository,
) {
	@Transactional
	fun addFavorite(
		principal: AuthenticatedUserPrincipal?,
		productId: Long,
	): FavoriteStatusResponse {
		val user = requireUser(principal)
		requireOnShelfProduct(productId)
		if (favoriteRepository.existsByUserIdAndProductId(userId = user.id, productId = productId)) {
			throw BusinessException(ErrorCode.PRODUCT_ALREADY_FAVORITED)
		}

		favoriteRepository.save(
			userId = user.id,
			productId = productId,
			now = LocalDateTime.now(),
		)
		return FavoriteStatusResponse(
			productId = productId,
			favorited = true,
		)
	}

	@Transactional
	fun removeFavorite(
		principal: AuthenticatedUserPrincipal?,
		productId: Long,
	): FavoriteStatusResponse {
		val user = requireUser(principal)
		val deleted = favoriteRepository.deleteByUserIdAndProductId(
			userId = user.id,
			productId = productId,
		)
		if (!deleted) {
			throw BusinessException(ErrorCode.FAVORITE_NOT_FOUND)
		}

		return FavoriteStatusResponse(
			productId = productId,
			favorited = false,
		)
	}

	@Transactional(readOnly = true)
	fun listMyFavorites(
		principal: AuthenticatedUserPrincipal?,
		page: Int,
		size: Int,
	): PageResponse<MyFavoriteProductResponse> {
		val user = requireUser(principal)
		validatePage(page = page, size = size)
		val favoritePage = favoriteRepository.findByUserId(
			userId = user.id,
			page = page,
			size = size,
		)
		val productIds = favoritePage.records.map { favorite -> favorite.productId }
		val productById = productRepository.findByIds(productIds).associateBy(Product::id)
		val coverImageByProductId = coverImageByProductId(productIds)
		val records = favoritePage.records.map { favorite ->
			val product = productById[favorite.productId]
				?: throw BusinessException(ErrorCode.PRODUCT_NOT_FOUND)
			MyFavoriteProductResponse.from(
				product = product,
				coverImageUrl = coverImageByProductId[product.id],
			)
		}

		return PageResponse.of(
			records = records,
			total = favoritePage.total,
			page = page,
			size = size,
		)
	}

	private fun requireUser(principal: AuthenticatedUserPrincipal?): AuthenticatedUserPrincipal {
		if (principal == null) {
			throw BusinessException(ErrorCode.UNAUTHENTICATED)
		}
		if (principal.role != UserRole.USER) {
			throw BusinessException(ErrorCode.USER_ROLE_OPERATION_NOT_ALLOWED)
		}

		return principal
	}

	private fun validatePage(page: Int, size: Int): Unit {
		if (page <= 0 || size <= 0) {
			throw BusinessException(ErrorCode.PAGE_PARAM_INVALID)
		}
	}

	private fun requireOnShelfProduct(productId: Long): Product {
		val product = productRepository.findById(productId)
			?: throw BusinessException(ErrorCode.PRODUCT_NOT_FOUND)
		if (product.status != ProductStatus.ON_SHELF) {
			throw BusinessException(ErrorCode.PRODUCT_NOT_ON_SHELF)
		}

		return product
	}

	private fun coverImageByProductId(productIds: List<Long>): Map<Long, String> {
		return productImageRepository.findByProductIds(productIds)
			.groupBy { image -> image.productId }
			.mapValues { entry -> entry.value.first().imageUrl }
	}
}
