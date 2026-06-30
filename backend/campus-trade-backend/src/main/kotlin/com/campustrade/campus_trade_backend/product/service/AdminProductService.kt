package com.campustrade.campus_trade_backend.product.service

import com.campustrade.campus_trade_backend.category.repository.ProductCategoryRepository
import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.product.domain.Product
import com.campustrade.campus_trade_backend.product.dto.AdminProductOffShelfRequest
import com.campustrade.campus_trade_backend.product.dto.ProductRejectRequest
import com.campustrade.campus_trade_backend.product.enums.ProductAuditActionType
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import com.campustrade.campus_trade_backend.product.repository.ProductAuditRecordRepository
import com.campustrade.campus_trade_backend.product.repository.ProductImageRepository
import com.campustrade.campus_trade_backend.product.repository.ProductRepository
import com.campustrade.campus_trade_backend.product.vo.AdminPendingProductResponse
import com.campustrade.campus_trade_backend.product.vo.AdminProductDetailResponse
import com.campustrade.campus_trade_backend.product.vo.AdminProductStatusResponse
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import com.campustrade.campus_trade_backend.user.enums.UserRole
import com.campustrade.campus_trade_backend.user.repository.UserRepository
import java.time.LocalDateTime
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AdminProductService(
	private val productRepository: ProductRepository,
	private val productImageRepository: ProductImageRepository,
	private val productAuditRecordRepository: ProductAuditRecordRepository,
	private val productCategoryRepository: ProductCategoryRepository,
	private val userRepository: UserRepository,
) {
	@Transactional(readOnly = true)
	fun listPendingReviewProducts(
		principal: AuthenticatedUserPrincipal?,
		page: Int,
		size: Int,
	): PageResponse<AdminPendingProductResponse> {
		requireAdmin(principal)
		validatePage(page = page, size = size)
		val productPage = productRepository.findByStatus(
			status = ProductStatus.PENDING_REVIEW,
			page = page,
			size = size,
		)
		val records = productPage.records.map { product ->
			AdminPendingProductResponse.from(
				product = product,
				sellerNickname = sellerNickname(product.sellerId),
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
	fun getAdminProductDetail(
		principal: AuthenticatedUserPrincipal?,
		productId: Long,
	): AdminProductDetailResponse {
		requireAdmin(principal)
		val product = findProduct(productId)
		val category = productCategoryRepository.findById(product.categoryId)
			?: throw BusinessException(ErrorCode.PRODUCT_CATEGORY_NOT_FOUND)
		val imageUrls = productImageRepository.findByProductIds(listOf(product.id))
			.map { image -> image.imageUrl }

		return AdminProductDetailResponse.from(
			product = product,
			sellerNickname = sellerNickname(product.sellerId),
			categoryName = category.name,
			imageUrls = imageUrls,
		)
	}

	@Transactional
	fun approveProduct(
		principal: AuthenticatedUserPrincipal?,
		productId: Long,
	): AdminProductStatusResponse {
		val admin = requireAdmin(principal)
		val product = findProduct(productId)
		if (product.status != ProductStatus.PENDING_REVIEW) {
			throw BusinessException(ErrorCode.PRODUCT_NOT_PENDING_REVIEW)
		}

		return updateStatusWithAuditRecord(
			product = product,
			adminId = admin.id,
			toStatus = ProductStatus.ON_SHELF,
			actionType = ProductAuditActionType.APPROVE,
			reason = null,
		)
	}

	@Transactional
	fun rejectProduct(
		principal: AuthenticatedUserPrincipal?,
		productId: Long,
		request: ProductRejectRequest,
	): AdminProductStatusResponse {
		val admin = requireAdmin(principal)
		val product = findProduct(productId)
		if (product.status != ProductStatus.PENDING_REVIEW) {
			throw BusinessException(ErrorCode.PRODUCT_NOT_PENDING_REVIEW)
		}
		val reason = requireReason(
			reason = request.reason,
			errorCode = ErrorCode.REJECT_REASON_REQUIRED,
		)

		return updateStatusWithAuditRecord(
			product = product,
			adminId = admin.id,
			toStatus = ProductStatus.REJECTED,
			actionType = ProductAuditActionType.REJECT,
			reason = reason,
		)
	}

	@Transactional
	fun offShelfProduct(
		principal: AuthenticatedUserPrincipal?,
		productId: Long,
		request: AdminProductOffShelfRequest,
	): AdminProductStatusResponse {
		val admin = requireAdmin(principal)
		val product = findProduct(productId)
		if (product.status != ProductStatus.ON_SHELF) {
			throw BusinessException(ErrorCode.PRODUCT_STATE_OPERATION_NOT_ALLOWED)
		}
		val reason = requireReason(
			reason = request.reason,
			errorCode = ErrorCode.OFF_SHELF_REASON_REQUIRED,
		)

		return updateStatusWithAuditRecord(
			product = product,
			adminId = admin.id,
			toStatus = ProductStatus.OFF_SHELF,
			actionType = ProductAuditActionType.OFF_SHELF,
			reason = reason,
		)
	}

	private fun updateStatusWithAuditRecord(
		product: Product,
		adminId: Long,
		toStatus: ProductStatus,
		actionType: ProductAuditActionType,
		reason: String?,
	): AdminProductStatusResponse {
		val now = LocalDateTime.now()
		val updatedProduct = productRepository.update(
			product.copy(
				status = toStatus,
				updatedAt = now,
			),
		)
		productAuditRecordRepository.save(
			productId = product.id,
			auditorId = adminId,
			actionType = actionType,
			fromStatus = product.status,
			toStatus = toStatus,
			reason = reason,
			now = now,
		)

		return AdminProductStatusResponse.from(updatedProduct)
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

	private fun validatePage(page: Int, size: Int): Unit {
		if (page <= 0 || size <= 0) {
			throw BusinessException(ErrorCode.PAGE_PARAM_INVALID)
		}
	}

	private fun findProduct(productId: Long): Product {
		return productRepository.findById(productId)
			?: throw BusinessException(ErrorCode.PRODUCT_NOT_FOUND)
	}

	private fun sellerNickname(sellerId: Long): String {
		return userRepository.findById(sellerId)?.nickname
			?: throw BusinessException(ErrorCode.RESOURCE_NOT_FOUND)
	}

	private fun requireReason(reason: String?, errorCode: ErrorCode): String {
		val trimmedReason = reason?.trim()
		if (trimmedReason.isNullOrEmpty()) {
			throw BusinessException(errorCode)
		}

		return trimmedReason
	}
}
