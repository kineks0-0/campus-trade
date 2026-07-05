package com.campustrade.campus_trade_backend.trade.service

import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.product.domain.Product
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import com.campustrade.campus_trade_backend.product.repository.ProductRepository
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import com.campustrade.campus_trade_backend.trade.domain.TradeAppointment
import com.campustrade.campus_trade_backend.trade.dto.TradeAppointmentCreateRequest
import com.campustrade.campus_trade_backend.trade.enums.TradeAppointmentRole
import com.campustrade.campus_trade_backend.trade.enums.TradeAppointmentStatus
import com.campustrade.campus_trade_backend.trade.repository.TradeAppointmentRepository
import com.campustrade.campus_trade_backend.trade.vo.MyTradeAppointmentResponse
import com.campustrade.campus_trade_backend.trade.vo.TradeAppointmentCompleteResponse
import com.campustrade.campus_trade_backend.trade.vo.TradeAppointmentStatusResponse
import com.campustrade.campus_trade_backend.user.enums.UserRole
import com.campustrade.campus_trade_backend.user.repository.UserRepository
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TradeAppointmentService(
	private val tradeAppointmentRepository: TradeAppointmentRepository,
	private val productRepository: ProductRepository,
	private val userRepository: UserRepository,
) {
	@Transactional
	fun createTradeAppointment(
		principal: AuthenticatedUserPrincipal?,
		request: TradeAppointmentCreateRequest,
	): TradeAppointmentStatusResponse {
		val buyer = requireUser(principal)
		val product = requireOnShelfProduct(requireNotNull(request.productId))
		if (product.sellerId == buyer.id) {
			throw BusinessException(ErrorCode.CANNOT_BUY_OWN_PRODUCT)
		}
		if (tradeAppointmentRepository.existsUnfinishedByBuyerIdAndProductId(buyerId = buyer.id, productId = product.id)) {
			throw BusinessException(ErrorCode.UNFINISHED_TRADE_APPOINTMENT_EXISTS)
		}

		val now = LocalDateTime.now()
		val appointment = tradeAppointmentRepository.saveNew(
			productId = product.id,
			buyerId = buyer.id,
			sellerId = product.sellerId,
			appointmentTime = parseAppointmentTime(requireNotNull(request.appointmentTime)),
			appointmentPlace = requireNotNull(request.appointmentPlace).trim(),
			remark = trimRemark(request.remark),
			now = now,
		)

		return TradeAppointmentStatusResponse.from(appointment)
	}

	@Transactional(readOnly = true)
	fun listMyTradeAppointments(
		principal: AuthenticatedUserPrincipal?,
		role: String?,
		status: String?,
		page: Int,
		size: Int,
	): PageResponse<MyTradeAppointmentResponse> {
		val user = requireUser(principal)
		validatePage(page = page, size = size)
		val tradeRole = parseRole(role)
		val tradeStatus = parseStatus(status)
		val appointmentPage = tradeAppointmentRepository.findByUserId(
			userId = user.id,
			role = tradeRole,
			status = tradeStatus,
			page = page,
			size = size,
		)
		val productTitleById = productTitleById(appointmentPage.records)
		val nicknameByUserId = nicknameByUserId(appointmentPage.records)
		val records = appointmentPage.records.map { appointment ->
			MyTradeAppointmentResponse.from(
				appointment = appointment,
				productTitle = requireNotNull(productTitleById[appointment.productId]),
				buyerNickname = requireNotNull(nicknameByUserId[appointment.buyerId]),
				sellerNickname = requireNotNull(nicknameByUserId[appointment.sellerId]),
			)
		}

		return PageResponse.of(
			records = records,
			total = appointmentPage.total,
			page = page,
			size = size,
		)
	}

	@Transactional
	fun confirmTradeAppointment(
		principal: AuthenticatedUserPrincipal?,
		appointmentId: Long,
	): TradeAppointmentStatusResponse {
		val user = requireUser(principal)
		val appointment = findAppointment(appointmentId)
		requireRelatedUser(userId = user.id, appointment = appointment)
		if (appointment.sellerId != user.id) {
			throw BusinessException(ErrorCode.ONLY_SELLER_CAN_CONFIRM_TRADE_APPOINTMENT)
		}
		if (appointment.status != TradeAppointmentStatus.PENDING_SELLER_CONFIRMATION) {
			throw BusinessException(ErrorCode.TRADE_APPOINTMENT_STATE_OPERATION_NOT_ALLOWED)
		}

		val now = LocalDateTime.now()
		val updatedAppointment = tradeAppointmentRepository.update(
			appointment.copy(
				status = TradeAppointmentStatus.CONFIRMED,
				confirmedAt = now,
				updatedAt = now,
			),
		)

		return TradeAppointmentStatusResponse.from(updatedAppointment)
	}

	@Transactional
	fun cancelTradeAppointment(
		principal: AuthenticatedUserPrincipal?,
		appointmentId: Long,
	): TradeAppointmentStatusResponse {
		val user = requireUser(principal)
		val appointment = findAppointment(appointmentId)
		requireRelatedUser(userId = user.id, appointment = appointment)
		if (appointment.status != TradeAppointmentStatus.PENDING_SELLER_CONFIRMATION &&
			appointment.status != TradeAppointmentStatus.CONFIRMED
		) {
			throw BusinessException(ErrorCode.TRADE_APPOINTMENT_STATE_OPERATION_NOT_ALLOWED)
		}

		val now = LocalDateTime.now()
		val updatedAppointment = tradeAppointmentRepository.update(
			appointment.copy(
				status = TradeAppointmentStatus.CANCELLED,
				cancelledAt = now,
				updatedAt = now,
			),
		)

		return TradeAppointmentStatusResponse.from(updatedAppointment)
	}

	@Transactional
	fun completeTradeAppointment(
		principal: AuthenticatedUserPrincipal?,
		appointmentId: Long,
	): TradeAppointmentCompleteResponse {
		val user = requireUser(principal)
		val appointment = findAppointment(appointmentId)
		requireRelatedUser(userId = user.id, appointment = appointment)
		if (appointment.sellerId != user.id) {
			throw BusinessException(ErrorCode.ONLY_SELLER_CAN_COMPLETE_TRADE_APPOINTMENT)
		}
		if (appointment.status != TradeAppointmentStatus.CONFIRMED) {
			throw BusinessException(ErrorCode.TRADE_APPOINTMENT_STATE_OPERATION_NOT_ALLOWED)
		}

		val now = LocalDateTime.now()
		val updatedAppointment = tradeAppointmentRepository.update(
			appointment.copy(
				status = TradeAppointmentStatus.COMPLETED,
				completedAt = now,
				updatedAt = now,
			),
		)
		val product = productRepository.findById(updatedAppointment.productId)
			?: throw BusinessException(ErrorCode.PRODUCT_NOT_FOUND)
		val updatedProduct = productRepository.update(
			product.copy(
				status = ProductStatus.SOLD,
				updatedAt = now,
			),
		)
		tradeAppointmentRepository.cancelUnfinishedByProductIdExcludingId(
			productId = updatedAppointment.productId,
			excludedAppointmentId = updatedAppointment.id,
			now = now,
		)

		return TradeAppointmentCompleteResponse.from(
			appointment = updatedAppointment,
			product = updatedProduct,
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

	private fun findAppointment(appointmentId: Long): TradeAppointment {
		return tradeAppointmentRepository.findById(appointmentId)
			?: throw BusinessException(ErrorCode.TRADE_APPOINTMENT_NOT_FOUND)
	}

	private fun requireRelatedUser(userId: Long, appointment: TradeAppointment): Unit {
		if (appointment.buyerId != userId && appointment.sellerId != userId) {
			throw BusinessException(ErrorCode.CANNOT_OPERATE_UNRELATED_TRADE_APPOINTMENT)
		}
	}

	private fun parseRole(role: String?): TradeAppointmentRole? {
		val value = role?.trim()
		if (value.isNullOrEmpty()) {
			return null
		}

		return runCatching { TradeAppointmentRole.valueOf(value) }
			.getOrElse { throw BusinessException(ErrorCode.REQUEST_PARAM_TYPE_ERROR) }
	}

	private fun parseStatus(status: String?): TradeAppointmentStatus? {
		val value = status?.trim()
		if (value.isNullOrEmpty()) {
			return null
		}

		return runCatching { TradeAppointmentStatus.valueOf(value) }
			.getOrElse { throw BusinessException(ErrorCode.REQUEST_PARAM_TYPE_ERROR) }
	}

	private fun parseAppointmentTime(appointmentTime: String): LocalDateTime {
		return runCatching { LocalDateTime.parse(appointmentTime.trim(), dateTimeFormatter) }
			.getOrElse { throw BusinessException(ErrorCode.REQUEST_PARAM_TYPE_ERROR) }
	}

	private fun trimRemark(remark: String?): String? {
		val trimmedRemark = remark?.trim()
		if (trimmedRemark.isNullOrEmpty()) {
			return null
		}

		return trimmedRemark
	}

	private fun productTitleById(appointments: List<TradeAppointment>): Map<Long, String> {
		val productIds = appointments.map(TradeAppointment::productId).distinct()
		return productRepository.findByIds(productIds).associate { product -> product.id to product.title }
	}

	private fun nicknameByUserId(appointments: List<TradeAppointment>): Map<Long, String> {
		return appointments.flatMap { appointment -> listOf(appointment.buyerId, appointment.sellerId) }
			.distinct()
			.associateWith(::nickname)
	}

	private fun nickname(userId: Long): String {
		return userRepository.findById(userId)?.nickname
			?: throw BusinessException(ErrorCode.RESOURCE_NOT_FOUND)
	}

	private companion object {
		private val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
	}
}
