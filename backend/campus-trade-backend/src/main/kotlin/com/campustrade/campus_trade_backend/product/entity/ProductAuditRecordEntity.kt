package com.campustrade.campus_trade_backend.product.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.campustrade.campus_trade_backend.product.domain.ProductAuditRecord
import com.campustrade.campus_trade_backend.product.enums.ProductAuditActionType
import com.campustrade.campus_trade_backend.product.enums.ProductStatus
import java.time.LocalDateTime

@TableName("product_audit_records")
class ProductAuditRecordEntity {
	@TableId(value = "id", type = IdType.AUTO)
	var id: Long? = null

	@TableField("product_id")
	var productId: Long = 0

	@TableField("auditor_id")
	var auditorId: Long = 0

	@TableField("action_type")
	var actionType: String = ""

	@TableField("from_status")
	var fromStatus: String = ""

	@TableField("to_status")
	var toStatus: String = ""

	var reason: String? = null

	@TableField("created_at")
	var createdAt: LocalDateTime = LocalDateTime.MIN

	fun toDomain(): ProductAuditRecord {
		return ProductAuditRecord(
			id = requireNotNull(id),
			productId = productId,
			auditorId = auditorId,
			actionType = ProductAuditActionType.valueOf(actionType),
			fromStatus = ProductStatus.valueOf(fromStatus),
			toStatus = ProductStatus.valueOf(toStatus),
			reason = reason,
			createdAt = createdAt,
		)
	}

	companion object {
		fun newRecord(
			productId: Long,
			auditorId: Long,
			actionType: ProductAuditActionType,
			fromStatus: ProductStatus,
			toStatus: ProductStatus,
			reason: String?,
			now: LocalDateTime,
		): ProductAuditRecordEntity {
			return ProductAuditRecordEntity().apply {
				this.productId = productId
				this.auditorId = auditorId
				this.actionType = actionType.name
				this.fromStatus = fromStatus.name
				this.toStatus = toStatus.name
				this.reason = reason
				this.createdAt = now
			}
		}
	}
}
