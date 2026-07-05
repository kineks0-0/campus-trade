package com.campustrade.campus_trade_backend.admin.controller

import com.campustrade.campus_trade_backend.admin.service.AdminDebugService
import com.campustrade.campus_trade_backend.admin.vo.DebugSeedResponse
import com.campustrade.campus_trade_backend.admin.vo.DebugStatusResponse
import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.config.OPEN_API_JWT_SECURITY_SCHEME
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "管理端调试", description = "管理员本地联调用调试接口")
@RestController
@RequestMapping("/api/admin/debug")
class AdminDebugController(
	private val adminDebugService: AdminDebugService,
) {
	@Operation(
		summary = "查询调试状态",
		description = "管理员查询本地调试工具启用状态和演示数据摘要",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@GetMapping("/status")
	fun getStatus(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
	): ApiResponse<DebugStatusResponse> {
		return ApiResponse.success(adminDebugService.getStatus(principal))
	}

	@Operation(
		summary = "填充演示数据",
		description = "管理员幂等创建本地联调用分类、用户和商品数据",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PostMapping("/seed")
	fun seedDemoData(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
	): ApiResponse<DebugSeedResponse> {
		return ApiResponse.success(adminDebugService.seedDemoData(principal))
	}
}
