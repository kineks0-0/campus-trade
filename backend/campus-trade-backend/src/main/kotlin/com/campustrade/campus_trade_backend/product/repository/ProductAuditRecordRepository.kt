package com.campustrade.campus_trade_backend.product.repository

import com.campustrade.campus_trade_backend.product.domain.ProductAuditRecord
import com.campustrade.campus_trade_backend.product.enums.ProductAuditActionType
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import java.time.LocalDateTime

interface ProductAuditRecordRepository {
	fun save(
		productId: Long,
		auditorId: Long,
		actionType: ProductAuditActionType,
		fromStatus: ProductStatus,
		toStatus: ProductStatus,
		reason: String?,
		now: LocalDateTime,
	): ProductAuditRecord
}
