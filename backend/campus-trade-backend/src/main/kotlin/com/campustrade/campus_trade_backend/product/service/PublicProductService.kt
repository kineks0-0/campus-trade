package com.campustrade.campus_trade_backend.product.service

import com.campustrade.campus_trade_backend.category.repository.ProductCategoryRepository
import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.product.domain.Product
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import com.campustrade.campus_trade_backend.product.repository.ProductImageRepository
import com.campustrade.campus_trade_backend.product.repository.ProductRepository
import com.campustrade.campus_trade_backend.product.vo.PublicProductDetailResponse
import com.campustrade.campus_trade_backend.product.vo.PublicProductListItemResponse
import com.campustrade.campus_trade_backend.user.repository.UserRepository
import java.math.BigDecimal
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PublicProductService(
	private val productRepository: ProductRepository,
	private val productImageRepository: ProductImageRepository,
	private val productCategoryRepository: ProductCategoryRepository,
	private val userRepository: UserRepository,
) {
	@Transactional(readOnly = true)
	fun listOnShelfProducts(
		keyword: String?,
		categoryId: Long?,
		minPrice: BigDecimal?,
		maxPrice: BigDecimal?,
		page: Int,
		size: Int,
	): PageResponse<PublicProductListItemResponse> {
		validatePage(page = page, size = size)
		val productPage = productRepository.searchOnShelf(
			keyword = keyword,
			categoryId = categoryId,
			minPrice = minPrice,
			maxPrice = maxPrice,
			page = page,
			size = size,
		)
		val categoryNameById = categoryNameById(productPage.records)
		val sellerNicknameById = sellerNicknameById(productPage.records)
		val coverImageByProductId = coverImageByProductId(productPage.records)
		val records = productPage.records.map { product ->
			PublicProductListItemResponse.from(
				product = product,
				categoryName = requireNotNull(categoryNameById[product.categoryId]),
				coverImageUrl = coverImageByProductId[product.id],
				sellerNickname = requireNotNull(sellerNicknameById[product.sellerId]),
			)
		}

		return PageResponse.of(
			records = records,
			total = productPage.total,
			page = page,
			size = size,
		)
	}

	@Transactional(readOnly = true)
	fun getOnShelfProductDetail(productId: Long): PublicProductDetailResponse {
		val product = findOnShelfProduct(productId)
		val imageUrls = productImageRepository.findByProductIds(listOf(product.id))
			.map { image -> image.imageUrl }

		return PublicProductDetailResponse.from(
			product = product,
			sellerNickname = sellerNickname(product.sellerId),
			categoryName = categoryName(product.categoryId),
			imageUrls = imageUrls,
		)
	}

	private fun validatePage(page: Int, size: Int): Unit {
		if (page <= 0 || size <= 0) {
			throw BusinessException(ErrorCode.PAGE_PARAM_INVALID)
		}
	}

	private fun findOnShelfProduct(productId: Long): Product {
		val product = productRepository.findById(productId)
			?: throw BusinessException(ErrorCode.PRODUCT_NOT_FOUND)
		if (product.status != ProductStatus.ON_SHELF) {
			throw BusinessException(ErrorCode.PRODUCT_NOT_ON_SHELF)
		}

		return product
	}

	private fun categoryNameById(products: List<Product>): Map<Long, String> {
		return products.map(Product::categoryId)
			.distinct()
			.associateWith(::categoryName)
	}

	private fun sellerNicknameById(products: List<Product>): Map<Long, String> {
		return products.map(Product::sellerId)
			.distinct()
			.associateWith(::sellerNickname)
	}

	private fun coverImageByProductId(products: List<Product>): Map<Long, String> {
		val productIds = products.map(Product::id)
		return productImageRepository.findByProductIds(productIds)
			.groupBy { image -> image.productId }
			.mapValues { entry -> entry.value.first().imageUrl }
	}

	private fun categoryName(categoryId: Long): String {
		return productCategoryRepository.findById(categoryId)?.name
			?: throw BusinessException(ErrorCode.PRODUCT_CATEGORY_NOT_FOUND)
	}

	private fun sellerNickname(sellerId: Long): String {
		return userRepository.findById(sellerId)?.nickname
			?: throw BusinessException(ErrorCode.RESOURCE_NOT_FOUND)
	}
}
