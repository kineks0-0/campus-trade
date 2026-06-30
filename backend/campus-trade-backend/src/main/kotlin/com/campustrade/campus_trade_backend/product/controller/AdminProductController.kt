package com.campustrade.campus_trade_backend.product.controller

import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.config.OPEN_API_JWT_SECURITY_SCHEME
import com.campustrade.campus_trade_backend.product.dto.AdminProductOffShelfRequest
import com.campustrade.campus_trade_backend.product.dto.ProductRejectRequest
import com.campustrade.campus_trade_backend.product.service.AdminProductService
import com.campustrade.campus_trade_backend.product.vo.AdminPendingProductResponse
import com.campustrade.campus_trade_backend.product.vo.AdminProductDetailResponse
import com.campustrade.campus_trade_backend.product.vo.AdminProductStatusResponse
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@Tag(name = "管理端商品", description = "管理员商品审核和违规商品处理接口")
@RestController
@RequestMapping("/api/admin/products")
class AdminProductController(
	private val adminProductService: AdminProductService,
) {
	@Operation(
		summary = "查询待审核商品",
		description = "管理员分页查询待审核商品列表",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@GetMapping("/pending-review")
	fun listPendingReviewProducts(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "页码，默认 1")
		@RequestParam(defaultValue = "1") page: Int,
		@Parameter(description = "每页数量，默认 10")
		@RequestParam(defaultValue = "10") size: Int,
	): ApiResponse<PageResponse<AdminPendingProductResponse>> {
		return ApiResponse.success(
			adminProductService.listPendingReviewProducts(
				principal = principal,
				page = page,
				size = size,
			),
		)
	}

	@Operation(
		summary = "查询后台商品详情",
		description = "管理员查询任意状态的商品详情",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@GetMapping("/{productId}")
	fun getAdminProductDetail(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "商品 ID", required = true)
		@PathVariable
		productId: Long,
	): ApiResponse<AdminProductDetailResponse> {
		return ApiResponse.success(adminProductService.getAdminProductDetail(principal, productId))
	}

	@Operation(
		summary = "通过商品审核",
		description = "管理员将待审核商品审核通过并上架",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PatchMapping("/{productId}/approve")
	fun approveProduct(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "商品 ID", required = true)
		@PathVariable
		productId: Long,
	): ApiResponse<AdminProductStatusResponse> {
		return ApiResponse.success(adminProductService.approveProduct(principal, productId))
	}

	@Operation(
		summary = "驳回商品审核",
		description = "管理员驳回待审核商品并写入驳回原因",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PatchMapping("/{productId}/reject")
	fun rejectProduct(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "商品 ID", required = true)
		@PathVariable
		productId: Long,
		@Valid @RequestBody request: ProductRejectRequest,
	): ApiResponse<AdminProductStatusResponse> {
		return ApiResponse.success(adminProductService.rejectProduct(principal, productId, request))
	}

	@Operation(
		summary = "下架违规商品",
		description = "管理员下架已上架违规商品并写入下架原因",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PatchMapping("/{productId}/off-shelf")
	fun offShelfProduct(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "商品 ID", required = true)
		@PathVariable
		productId: Long,
		@Valid @RequestBody request: AdminProductOffShelfRequest,
	): ApiResponse<AdminProductStatusResponse> {
		return ApiResponse.success(adminProductService.offShelfProduct(principal, productId, request))
	}
}
