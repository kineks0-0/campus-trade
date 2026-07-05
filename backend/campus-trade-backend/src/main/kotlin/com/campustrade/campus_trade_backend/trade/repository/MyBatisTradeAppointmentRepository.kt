package com.campustrade.campus_trade_backend.trade.repository

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper
import com.campustrade.campus_trade_backend.trade.domain.TradeAppointment
import com.campustrade.campus_trade_backend.trade.domain.TradeAppointmentPage
import com.campustrade.campus_trade_backend.trade.entity.TradeAppointmentEntity
import com.campustrade.campus_trade_backend.trade.enums.TradeAppointmentRole
import com.campustrade.campus_trade_backend.trade.enums.TradeAppointmentStatus
import com.campustrade.campus_trade_backend.trade.mapper.TradeAppointmentMapper
import java.time.LocalDateTime
import org.springframework.stereotype.Repository

@Repository
class MyBatisTradeAppointmentRepository(
	private val tradeAppointmentMapper: TradeAppointmentMapper,
) : TradeAppointmentRepository {
	override fun saveNew(
		productId: Long,
		buyerId: Long,
		sellerId: Long,
		appointmentTime: LocalDateTime,
		appointmentPlace: String,
		remark: String?,
		now: LocalDateTime,
	): TradeAppointment {
		val entity = TradeAppointmentEntity.newAppointment(
			productId = productId,
			buyerId = buyerId,
			sellerId = sellerId,
			status = TradeAppointmentStatus.PENDING_SELLER_CONFIRMATION,
			appointmentTime = appointmentTime,
			appointmentPlace = appointmentPlace,
			remark = remark,
			now = now,
		)

		tradeAppointmentMapper.insert(entity)
		return entity.toDomain()
	}

	override fun findById(id: Long): TradeAppointment? {
		return tradeAppointmentMapper.selectById(id)?.toDomain()
	}

	override fun findByUserId(
		userId: Long,
		role: TradeAppointmentRole?,
		status: TradeAppointmentStatus?,
		page: Int,
		size: Int,
	): TradeAppointmentPage {
		val countQuery = userQuery(userId = userId, role = role, status = status)
		val total = tradeAppointmentMapper.selectCount(countQuery)
		val offset = (page - 1) * size
		val listQuery = userQuery(userId = userId, role = role, status = status)
			.orderByDesc(TradeAppointmentColumns.CREATED_AT, TradeAppointmentColumns.ID)
			.last("LIMIT $offset, $size")
		val records = tradeAppointmentMapper.selectList(listQuery).map(TradeAppointmentEntity::toDomain)

		return TradeAppointmentPage(
			records = records,
			total = total,
		)
	}

	override fun existsUnfinishedByBuyerIdAndProductId(buyerId: Long, productId: Long): Boolean {
		val query = QueryWrapper<TradeAppointmentEntity>()
			.eq(TradeAppointmentColumns.BUYER_ID, buyerId)
			.eq(TradeAppointmentColumns.PRODUCT_ID, productId)
			.`in`(TradeAppointmentColumns.STATUS, unfinishedStatusNames())

		return tradeAppointmentMapper.selectCount(query) > 0L
	}

	override fun update(appointment: TradeAppointment): TradeAppointment {
		val entity = TradeAppointmentEntity.fromDomain(appointment)
		tradeAppointmentMapper.updateById(entity)
		return appointment
	}

	override fun cancelUnfinishedByProductIdExcludingId(
		productId: Long,
		excludedAppointmentId: Long,
		now: LocalDateTime,
	): Int {
		val update = UpdateWrapper<TradeAppointmentEntity>()
			.eq(TradeAppointmentColumns.PRODUCT_ID, productId)
			.ne(TradeAppointmentColumns.ID, excludedAppointmentId)
			.`in`(TradeAppointmentColumns.STATUS, unfinishedStatusNames())
			.set(TradeAppointmentColumns.STATUS, TradeAppointmentStatus.CANCELLED.name)
			.set(TradeAppointmentColumns.CANCELLED_AT, now)
			.set(TradeAppointmentColumns.UPDATED_AT, now)

		return tradeAppointmentMapper.update(null, update)
	}

	private fun userQuery(
		userId: Long,
		role: TradeAppointmentRole?,
		status: TradeAppointmentStatus?,
	): QueryWrapper<TradeAppointmentEntity> {
		val query = QueryWrapper<TradeAppointmentEntity>()

		when (role) {
			TradeAppointmentRole.BUYER -> query.eq(TradeAppointmentColumns.BUYER_ID, userId)
			TradeAppointmentRole.SELLER -> query.eq(TradeAppointmentColumns.SELLER_ID, userId)
			null -> query.and { nested ->
				nested.eq(TradeAppointmentColumns.BUYER_ID, userId)
					.or()
					.eq(TradeAppointmentColumns.SELLER_ID, userId)
			}
		}
		if (status != null) {
			query.eq(TradeAppointmentColumns.STATUS, status.name)
		}

		return query
	}

	private fun unfinishedStatusNames(): List<String> {
		return listOf(
			TradeAppointmentStatus.PENDING_SELLER_CONFIRMATION.name,
			TradeAppointmentStatus.CONFIRMED.name,
		)
	}
}

private object TradeAppointmentColumns {
	const val ID: String = "id"
	const val PRODUCT_ID: String = "product_id"
	const val BUYER_ID: String = "buyer_id"
	const val SELLER_ID: String = "seller_id"
	const val STATUS: String = "status"
	const val CANCELLED_AT: String = "cancelled_at"
	const val CREATED_AT: String = "created_at"
	const val UPDATED_AT: String = "updated_at"
}
