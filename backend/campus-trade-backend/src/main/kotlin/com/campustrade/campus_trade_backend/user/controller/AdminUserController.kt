package com.campustrade.campus_trade_backend.user.controller

import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.config.OPEN_API_JWT_SECURITY_SCHEME
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import com.campustrade.campus_trade_backend.user.service.AdminUserService
import com.campustrade.campus_trade_backend.user.vo.AdminUserResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@Tag(name = "管理端用户", description = "管理员用户查询接口")
@RestController
@RequestMapping("/api/admin/users")
class AdminUserController(
	private val adminUserService: AdminUserService,
) {
	@Operation(
		summary = "查询用户列表",
		description = "管理员分页查询用户列表，支持按账号或昵称关键词筛选",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@GetMapping
	fun listUsers(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "用户账号或昵称关键词")
		@RequestParam(required = false) keyword: String?,
		@Parameter(description = "页码，默认 1")
		@RequestParam(defaultValue = "1") page: Int,
		@Parameter(description = "每页数量，默认 10")
		@RequestParam(defaultValue = "10") size: Int,
	): ApiResponse<PageResponse<AdminUserResponse>> {
		return ApiResponse.success(
			adminUserService.listUsers(
				principal = principal,
				keyword = keyword,
				page = page,
				size = size,
			),
		)
	}
}
