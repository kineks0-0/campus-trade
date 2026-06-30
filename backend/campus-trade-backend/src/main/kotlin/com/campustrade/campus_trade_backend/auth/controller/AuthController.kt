package com.campustrade.campus_trade_backend.auth.controller

import com.campustrade.campus_trade_backend.auth.dto.LoginRequest
import com.campustrade.campus_trade_backend.auth.dto.RegisterRequest
import com.campustrade.campus_trade_backend.auth.service.AuthService
import com.campustrade.campus_trade_backend.auth.vo.AuthUserResponse
import com.campustrade.campus_trade_backend.auth.vo.LoginResponse
import com.campustrade.campus_trade_backend.config.OPEN_API_JWT_SECURITY_SCHEME
import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Tag(name = "用户与鉴权", description = "用户注册、登录和当前登录用户查询接口")
@RestController
@RequestMapping("/api/auth")
class AuthController(
	private val authService: AuthService,
) {
	@Operation(summary = "注册账号", description = "未登录用户注册普通用户账号")
	@PostMapping("/register")
	fun register(@Valid @RequestBody request: RegisterRequest): ApiResponse<AuthUserResponse> {
		return ApiResponse.success(authService.register(request))
	}

	@Operation(summary = "登录系统", description = "账号密码登录，登录成功后返回 JWT 和当前用户信息")
	@PostMapping("/login")
	fun login(@Valid @RequestBody request: LoginRequest): ApiResponse<LoginResponse> {
		return ApiResponse.success(authService.login(request))
	}

	@Operation(
		summary = "查询当前登录用户",
		description = "根据请求头中的 JWT 查询当前登录用户",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@GetMapping("/me")
	fun me(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
	): ApiResponse<AuthUserResponse> {
		return ApiResponse.success(authService.getCurrentUser(principal))
	}
}
