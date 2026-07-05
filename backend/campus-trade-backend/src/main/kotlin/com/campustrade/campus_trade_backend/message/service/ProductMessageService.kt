package com.campustrade.campus_trade_backend.message.service

import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.message.domain.ProductMessage
import com.campustrade.campus_trade_backend.message.dto.ProductMessageCreateRequest
import com.campustrade.campus_trade_backend.message.repository.ProductMessageRepository
import com.campustrade.campus_trade_backend.message.vo.ProductMessageCreateResponse
import com.campustrade.campus_trade_backend.message.vo.ProductMessageListItemResponse
import com.campustrade.campus_trade_backend.product.domain.Product
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import com.campustrade.campus_trade_backend.product.repository.ProductRepository
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import com.campustrade.campus_trade_backend.user.enums.UserRole
import com.campustrade.campus_trade_backend.user.repository.UserRepository
import java.time.LocalDateTime
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProductMessageService(
	private val productMessageRepository: ProductMessageRepository,
	private val productRepository: ProductRepository,
	private val userRepository: UserRepository,
) {
	@Transactional(readOnly = true)
	fun listProductMessages(
		productId: Long,
		page: Int,
		size: Int,
	): PageResponse<ProductMessageListItemResponse> {
		validatePage(page = page, size = size)
		requireOnShelfProduct(productId)
		val messagePage = productMessageRepository.findByProductId(
			productId = productId,
			page = page,
			size = size,
		)
		val nicknameByUserId = nicknameByUserId(messagePage.records)
		val records = messagePage.records.map { message ->
			ProductMessageListItemResponse.from(
				message = message,
				nickname = requireNotNull(nicknameByUserId[message.userId]),
			)
		}

		return PageResponse.of(
			records = records,
			total = messagePage.total,
			page = page,
			size = size,
		)
	}

	@Transactional
	fun createProductMessage(
		principal: AuthenticatedUserPrincipal?,
		productId: Long,
		request: ProductMessageCreateRequest,
	): ProductMessageCreateResponse {
		val user = requireUser(principal)
		requireOnShelfProduct(productId)
		val content = requireContent(request.content)
		val message = productMessageRepository.save(
			productId = productId,
			userId = user.id,
			content = content,
			now = LocalDateTime.now(),
		)

		return ProductMessageCreateResponse.from(message)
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

	private fun requireContent(content: String?): String {
		val trimmedContent = content?.trim()
		if (trimmedContent.isNullOrEmpty()) {
			throw BusinessException(ErrorCode.MESSAGE_CONTENT_REQUIRED)
		}

		return trimmedContent
	}

	private fun nicknameByUserId(messages: List<ProductMessage>): Map<Long, String> {
		return messages.map(ProductMessage::userId)
			.distinct()
			.associateWith(::nickname)
	}

	private fun nickname(userId: Long): String {
		return userRepository.findById(userId)?.nickname
			?: throw BusinessException(ErrorCode.RESOURCE_NOT_FOUND)
	}
}
