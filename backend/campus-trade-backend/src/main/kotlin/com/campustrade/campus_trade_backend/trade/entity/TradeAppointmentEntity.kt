package com.campustrade.campus_trade_backend.trade.entity

import com.baomidou.mybatisplus.annotation.IdType
import com.baomidou.mybatisplus.annotation.TableField
import com.baomidou.mybatisplus.annotation.TableId
import com.baomidou.mybatisplus.annotation.TableName
import com.campustrade.campus_trade_backend.trade.domain.TradeAppointment
import com.campustrade.campus_trade_backend.trade.enums.TradeAppointmentStatus
import java.time.LocalDateTime

@TableName("trade_appointments")
class TradeAppointmentEntity {
	@TableId(value = "id", type = IdType.AUTO)
	var id: Long? = null

	@TableField("product_id")
	var productId: Long = 0

	@TableField("buyer_id")
	var buyerId: Long = 0

	@TableField("seller_id")
	var sellerId: Long = 0

	var status: String = ""

	@TableField("appointment_time")
	var appointmentTime: LocalDateTime = LocalDateTime.MIN

	@TableField("appointment_place")
	var appointmentPlace: String = ""

	var remark: String? = null

	@TableField("confirmed_at")
	var confirmedAt: LocalDateTime? = null

	@TableField("cancelled_at")
	var cancelledAt: LocalDateTime? = null

	@TableField("completed_at")
	var completedAt: LocalDateTime? = null

	@TableField("created_at")
	var createdAt: LocalDateTime = LocalDateTime.MIN

	@TableField("updated_at")
	var updatedAt: LocalDateTime = LocalDateTime.MIN

	fun toDomain(): TradeAppointment {
		return TradeAppointment(
			id = requireNotNull(id),
			productId = productId,
			buyerId = buyerId,
			sellerId = sellerId,
			status = TradeAppointmentStatus.valueOf(status),
			appointmentTime = appointmentTime,
			appointmentPlace = appointmentPlace,
			remark = remark,
			confirmedAt = confirmedAt,
			cancelledAt = cancelledAt,
			completedAt = completedAt,
			createdAt = createdAt,
			updatedAt = updatedAt,
		)
	}

	companion object {
		fun newAppointment(
			productId: Long,
			buyerId: Long,
			sellerId: Long,
			status: TradeAppointmentStatus,
			appointmentTime: LocalDateTime,
			appointmentPlace: String,
			remark: String?,
			now: LocalDateTime,
		): TradeAppointmentEntity {
			return TradeAppointmentEntity().apply {
				this.productId = productId
				this.buyerId = buyerId
				this.sellerId = sellerId
				this.status = status.name
				this.appointmentTime = appointmentTime
				this.appointmentPlace = appointmentPlace
				this.remark = remark
				this.createdAt = now
				this.updatedAt = now
			}
		}

		fun fromDomain(appointment: TradeAppointment): TradeAppointmentEntity {
			return TradeAppointmentEntity().apply {
				this.id = appointment.id
				this.productId = appointment.productId
				this.buyerId = appointment.buyerId
				this.sellerId = appointment.sellerId
				this.status = appointment.status.name
				this.appointmentTime = appointment.appointmentTime
				this.appointmentPlace = appointment.appointmentPlace
				this.remark = appointment.remark
				this.confirmedAt = appointment.confirmedAt
				this.cancelledAt = appointment.cancelledAt
				this.completedAt = appointment.completedAt
				this.createdAt = appointment.createdAt
				this.updatedAt = appointment.updatedAt
			}
		}
	}
}
