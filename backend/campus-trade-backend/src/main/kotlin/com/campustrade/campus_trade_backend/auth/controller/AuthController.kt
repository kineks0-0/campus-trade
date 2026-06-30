package com.campustrade.campus_trade_backend.auth.controller

import com.campustrade.campus_trade_backend.auth.dto.LoginRequest
import com.campustrade.campus_trade_backend.auth.dto.RegisterRequest
import com.campustrade.campus_trade_backend.auth.service.AuthService
import com.campustrade.campus_trade_backend.auth.vo.AuthUserResponse
import com.campustrade.campus_trade_backend.auth.vo.LoginResponse
import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthController(
	private val authService: AuthService,
) {
	@PostMapping("/register")
	fun register(@Valid @RequestBody request: RegisterRequest): ApiResponse<AuthUserResponse> {
		return ApiResponse.success(authService.register(request))
	}

	@PostMapping("/login")
	fun login(@Valid @RequestBody request: LoginRequest): ApiResponse<LoginResponse> {
		return ApiResponse.success(authService.login(request))
	}

	@GetMapping("/me")
	fun me(@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?): ApiResponse<AuthUserResponse> {
		return ApiResponse.success(authService.getCurrentUser(principal))
	}
}
