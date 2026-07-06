package com.campustrade.campus_trade_backend.settings.controller

import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.config.OPEN_API_JWT_SECURITY_SCHEME
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import com.campustrade.campus_trade_backend.settings.dto.PlatformSettingsUpdateRequest
import com.campustrade.campus_trade_backend.settings.service.PlatformSettingsService
import com.campustrade.campus_trade_backend.settings.vo.PlatformSettingsResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "管理端设置", description = "管理员平台设置接口")
@RestController
@RequestMapping("/api/admin/settings")
class AdminSettingsController(
	private val platformSettingsService: PlatformSettingsService,
) {
	@Operation(
		summary = "查询平台设置",
		description = "管理员查询平台设置",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@GetMapping
	fun getSettings(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
	): ApiResponse<PlatformSettingsResponse> {
		return ApiResponse.success(platformSettingsService.getSettings(principal))
	}

	@Operation(
		summary = "更新平台设置",
		description = "管理员更新平台设置",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PutMapping
	fun updateSettings(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Valid @RequestBody request: PlatformSettingsUpdateRequest,
	): ApiResponse<PlatformSettingsResponse> {
		return ApiResponse.success(platformSettingsService.updateSettings(principal, request))
	}
}
