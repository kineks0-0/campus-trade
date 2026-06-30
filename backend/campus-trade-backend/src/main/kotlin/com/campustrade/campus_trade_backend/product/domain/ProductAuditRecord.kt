package com.campustrade.campus_trade_backend.product.domain

import com.campustrade.campus_trade_backend.product.enums.ProductAuditActionType
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import java.time.LocalDateTime

data class ProductAuditRecord(
	val id: Long,
	val productId: Long,
	val auditorId: Long,
	val actionType: ProductAuditActionType,
	val fromStatus: ProductStatus,
	val toStatus: ProductStatus,
	val reason: String?,
	val createdAt: LocalDateTime,
)
