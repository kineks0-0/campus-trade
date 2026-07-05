package com.campustrade.campus_trade_backend.trade.controller

import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.config.OPEN_API_JWT_SECURITY_SCHEME
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import com.campustrade.campus_trade_backend.trade.dto.TradeAppointmentCreateRequest
import com.campustrade.campus_trade_backend.trade.service.TradeAppointmentService
import com.campustrade.campus_trade_backend.trade.vo.MyTradeAppointmentResponse
import com.campustrade.campus_trade_backend.trade.vo.TradeAppointmentCompleteResponse
import com.campustrade.campus_trade_backend.trade.vo.TradeAppointmentStatusResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@Tag(name = "交易预约", description = "普通用户交易预约创建、查询和状态流转接口")
@RestController
@RequestMapping("/api/user/trade-appointments")
class TradeAppointmentController(
	private val tradeAppointmentService: TradeAppointmentService,
) {
	@Operation(
		summary = "发起交易预约",
		description = "普通用户对已上架商品发起线下交易预约",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PostMapping
	fun createTradeAppointment(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Valid @RequestBody request: TradeAppointmentCreateRequest,
	): ApiResponse<TradeAppointmentStatusResponse> {
		return ApiResponse.success(
			tradeAppointmentService.createTradeAppointment(
				principal = principal,
				request = request,
			),
		)
	}

	@Operation(
		summary = "查询我的交易预约",
		description = "普通用户分页查询自己作为买家或卖家的交易预约",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@GetMapping
	fun listMyTradeAppointments(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "交易身份，取值为 BUYER 或 SELLER")
		@RequestParam(required = false) role: String?,
		@Parameter(description = "交易预约状态")
		@RequestParam(required = false) status: String?,
		@Parameter(description = "页码，默认 1")
		@RequestParam(defaultValue = "1") page: Int,
		@Parameter(description = "每页数量，默认 10")
		@RequestParam(defaultValue = "10") size: Int,
	): ApiResponse<PageResponse<MyTradeAppointmentResponse>> {
		return ApiResponse.success(
			tradeAppointmentService.listMyTradeAppointments(
				principal = principal,
				role = role,
				status = status,
				page = page,
				size = size,
			),
		)
	}

	@Operation(
		summary = "确认交易预约",
		description = "卖家确认待确认交易预约",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PatchMapping("/{appointmentId}/confirm")
	fun confirmTradeAppointment(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "交易预约 ID", required = true)
		@PathVariable
		appointmentId: Long,
	): ApiResponse<TradeAppointmentStatusResponse> {
		return ApiResponse.success(
			tradeAppointmentService.confirmTradeAppointment(
				principal = principal,
				appointmentId = appointmentId,
			),
		)
	}

	@Operation(
		summary = "取消交易预约",
		description = "买家或卖家取消未完成交易预约",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PatchMapping("/{appointmentId}/cancel")
	fun cancelTradeAppointment(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "交易预约 ID", required = true)
		@PathVariable
		appointmentId: Long,
	): ApiResponse<TradeAppointmentStatusResponse> {
		return ApiResponse.success(
			tradeAppointmentService.cancelTradeAppointment(
				principal = principal,
				appointmentId = appointmentId,
			),
		)
	}

	@Operation(
		summary = "确认交易完成",
		description = "卖家确认交易完成，并将商品流转为已交易",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PatchMapping("/{appointmentId}/complete")
	fun completeTradeAppointment(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "交易预约 ID", required = true)
		@PathVariable
		appointmentId: Long,
	): ApiResponse<TradeAppointmentCompleteResponse> {
		return ApiResponse.success(
			tradeAppointmentService.completeTradeAppointment(
				principal = principal,
				appointmentId = appointmentId,
			),
		)
	}
}
