package com.campustrade.campus_trade_backend.admin.controller

import com.campustrade.campus_trade_backend.admin.service.AdminStatisticsService
import com.campustrade.campus_trade_backend.admin.vo.AdminStatisticsOverviewResponse
import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.config.OPEN_API_JWT_SECURITY_SCHEME
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "管理端统计", description = "管理员后台基础统计接口")
@RestController
@RequestMapping("/api/admin/statistics")
class AdminStatisticsController(
	private val adminStatisticsService: AdminStatisticsService,
) {
	@Operation(
		summary = "查询后台基础统计",
		description = "管理员查询商品和用户基础统计数据",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@GetMapping("/overview")
	fun getOverview(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
	): ApiResponse<AdminStatisticsOverviewResponse> {
		return ApiResponse.success(adminStatisticsService.getOverview(principal))
	}
}
