package com.campustrade.campus_trade_backend.product.service

import com.campustrade.campus_trade_backend.category.repository.ProductCategoryRepository
import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.product.domain.Product
import com.campustrade.campus_trade_backend.product.dto.ProductPublishRequest
import com.campustrade.campus_trade_backend.product.enums.ProductAuditActionType
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import com.campustrade.campus_trade_backend.product.repository.ProductAuditRecordRepository
import com.campustrade.campus_trade_backend.product.repository.ProductImageRepository
import com.campustrade.campus_trade_backend.product.repository.ProductRepository
import com.campustrade.campus_trade_backend.product.vo.MyProductListItemResponse
import com.campustrade.campus_trade_backend.product.vo.ProductOffShelfResponse
import com.campustrade.campus_trade_backend.product.vo.ProductPublishResponse
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import com.campustrade.campus_trade_backend.settings.service.PlatformSettingsService
import com.campustrade.campus_trade_backend.user.enums.UserRole
import java.time.LocalDateTime
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProductService(
	private val productCategoryRepository: ProductCategoryRepository,
	private val productRepository: ProductRepository,
	private val productImageRepository: ProductImageRepository,
	private val productAuditRecordRepository: ProductAuditRecordRepository,
	private val platformSettingsService: PlatformSettingsService,
) {
	@Transactional
	fun publishProduct(
		principal: AuthenticatedUserPrincipal?,
		request: ProductPublishRequest,
	): ProductPublishResponse {
		val user = requireUser(principal)
		val category = productCategoryRepository.findById(requireNotNull(request.categoryId))
			?: throw BusinessException(ErrorCode.PRODUCT_CATEGORY_NOT_FOUND)
		if (!category.enabled) {
			throw BusinessException(ErrorCode.PRODUCT_CATEGORY_DISABLED)
		}

		val now = LocalDateTime.now()
		val product = productRepository.saveNew(
			sellerId = user.id,
			categoryId = category.id,
			title = request.title.trim(),
			description = request.description.trim(),
			price = requireNotNull(request.price),
			status = ProductStatus.PENDING_REVIEW,
			now = now,
		)
		productImageRepository.saveAll(
			productId = product.id,
			imageUrls = request.imageUrls.map(String::trim),
			now = now,
		)

		return ProductPublishResponse.from(applyAutoApprovalIfEnabled(product = product, now = now))
	}

	@Transactional(readOnly = true)
	fun listMyProducts(
		principal: AuthenticatedUserPrincipal?,
		status: String?,
		page: Int,
		size: Int,
	): PageResponse<MyProductListItemResponse> {
		val user = requireUser(principal)
		validatePage(page = page, size = size)
		val productStatus = parseStatus(status)
		val productPage = productRepository.findBySellerId(
			sellerId = user.id,
			status = productStatus,
			page = page,
			size = size,
		)
		val coverImageByProductId = coverImageByProductId(productPage.records)
		val records = productPage.records.map { product ->
			MyProductListItemResponse.from(
				product = product,
				coverImageUrl = coverImageByProductId[product.id],
			)
		}

		return PageResponse.of(
			records = records,
			total = productPage.total,
			page = page,
			size = size,
		)
	}

	@Transactional
	fun offShelfProduct(
		principal: AuthenticatedUserPrincipal?,
		productId: Long,
	): ProductOffShelfResponse {
		val user = requireUser(principal)
		val product = productRepository.findById(productId)
			?: throw BusinessException(ErrorCode.PRODUCT_NOT_FOUND)
		if (product.sellerId != user.id) {
			throw BusinessException(ErrorCode.CANNOT_OPERATE_OTHERS_PRODUCT)
		}
		if (product.status != ProductStatus.ON_SHELF) {
			throw BusinessException(ErrorCode.PRODUCT_STATE_OPERATION_NOT_ALLOWED)
		}

		val updatedProduct = product.copy(
			status = ProductStatus.OFF_SHELF,
			updatedAt = LocalDateTime.now(),
		)
		return ProductOffShelfResponse.from(productRepository.update(updatedProduct))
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

	private fun parseStatus(status: String?): ProductStatus? {
		val value = status?.trim()
		if (value.isNullOrEmpty()) {
			return null
		}

		return runCatching { ProductStatus.valueOf(value) }
			.getOrElse { throw BusinessException(ErrorCode.REQUEST_PARAM_TYPE_ERROR) }
	}

	private fun coverImageByProductId(products: List<Product>): Map<Long, String> {
		val productIds = products.map(Product::id)
		return productImageRepository.findByProductIds(productIds)
			.groupBy { image -> image.productId }
			.mapValues { entry -> entry.value.first().imageUrl }
	}

	private fun applyAutoApprovalIfEnabled(product: Product, now: LocalDateTime): Product {
		val settings = platformSettingsService.currentSettings()
		if (!settings.autoApproveProductReview) {
			return product
		}

		val auditorId = requireNotNull(settings.productReviewUpdatedBy) {
			"Product review auto approval auditor must exist when enabled"
		}
		val approvedProduct = productRepository.update(
			product.copy(
				status = ProductStatus.ON_SHELF,
				updatedAt = now,
			),
		)
		productAuditRecordRepository.save(
			productId = product.id,
			auditorId = auditorId,
			actionType = ProductAuditActionType.APPROVE,
			fromStatus = ProductStatus.PENDING_REVIEW,
			toStatus = ProductStatus.ON_SHELF,
			reason = AUTO_APPROVAL_REASON,
			now = now,
		)

		return approvedProduct
	}

	private companion object {
		private const val AUTO_APPROVAL_REASON: String = "自动通过商品审批"
	}
}
