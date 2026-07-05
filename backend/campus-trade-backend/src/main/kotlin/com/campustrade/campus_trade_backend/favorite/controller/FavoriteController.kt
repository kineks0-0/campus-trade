package com.campustrade.campus_trade_backend.favorite.controller

import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.config.OPEN_API_JWT_SECURITY_SCHEME
import com.campustrade.campus_trade_backend.favorite.service.FavoriteService
import com.campustrade.campus_trade_backend.favorite.vo.FavoriteStatusResponse
import com.campustrade.campus_trade_backend.favorite.vo.MyFavoriteProductResponse
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@Tag(name = "商品收藏", description = "普通用户商品收藏接口")
@RestController
@RequestMapping("/api/user/favorites")
class FavoriteController(
	private val favoriteService: FavoriteService,
) {
	@Operation(
		summary = "收藏商品",
		description = "普通用户收藏已上架商品",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PostMapping("/{productId}")
	fun addFavorite(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "商品 ID", required = true)
		@PathVariable
		productId: Long,
	): ApiResponse<FavoriteStatusResponse> {
		return ApiResponse.success(favoriteService.addFavorite(principal = principal, productId = productId))
	}

	@Operation(
		summary = "取消收藏",
		description = "普通用户取消已收藏商品",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@DeleteMapping("/{productId}")
	fun removeFavorite(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "商品 ID", required = true)
		@PathVariable
		productId: Long,
	): ApiResponse<FavoriteStatusResponse> {
		return ApiResponse.success(favoriteService.removeFavorite(principal = principal, productId = productId))
	}

	@Operation(
		summary = "查询我的收藏",
		description = "普通用户分页查询自己的收藏商品",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@GetMapping
	fun listMyFavorites(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "页码，默认 1")
		@RequestParam(defaultValue = "1") page: Int,
		@Parameter(description = "每页数量，默认 10")
		@RequestParam(defaultValue = "10") size: Int,
	): ApiResponse<PageResponse<MyFavoriteProductResponse>> {
		return ApiResponse.success(
			favoriteService.listMyFavorites(
				principal = principal,
				page = page,
				size = size,
			),
		)
	}
}
