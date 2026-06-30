package com.campustrade.campus_trade_backend.product.repository

import com.campustrade.campus_trade_backend.product.domain.ProductAuditRecord
import com.campustrade.campus_trade_backend.product.entity.ProductAuditRecordEntity
import com.campustrade.campus_trade_backend.product.enums.ProductAuditActionType
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import com.campustrade.campus_trade_backend.product.mapper.ProductAuditRecordMapper
import java.time.LocalDateTime
import org.springframework.stereotype.Repository

@Repository
class MyBatisProductAuditRecordRepository(
	private val productAuditRecordMapper: ProductAuditRecordMapper,
) : ProductAuditRecordRepository {
	override fun save(
		productId: Long,
		auditorId: Long,
		actionType: ProductAuditActionType,
		fromStatus: ProductStatus,
		toStatus: ProductStatus,
		reason: String?,
		now: LocalDateTime,
	): ProductAuditRecord {
		val entity = ProductAuditRecordEntity.newRecord(
			productId = productId,
			auditorId = auditorId,
			actionType = actionType,
			fromStatus = fromStatus,
			toStatus = toStatus,
			reason = reason,
			now = now,
		)
		productAuditRecordMapper.insert(entity)
		return entity.toDomain()
	}
}
