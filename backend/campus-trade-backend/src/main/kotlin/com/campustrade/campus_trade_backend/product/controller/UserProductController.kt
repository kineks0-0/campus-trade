package com.campustrade.campus_trade_backend.product.controller

import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.config.OPEN_API_JWT_SECURITY_SCHEME
import com.campustrade.campus_trade_backend.product.dto.ProductPublishRequest
import com.campustrade.campus_trade_backend.product.service.ProductService
import com.campustrade.campus_trade_backend.product.vo.MyProductListItemResponse
import com.campustrade.campus_trade_backend.product.vo.ProductOffShelfResponse
import com.campustrade.campus_trade_backend.product.vo.ProductPublishResponse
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
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@Tag(name = "用户商品", description = "普通用户商品发布和个人商品管理接口")
@RestController
@RequestMapping("/api/user/products")
class UserProductController(
	private val productService: ProductService,
) {
	@Operation(
		summary = "发布商品",
		description = "普通用户发布商品，新商品固定进入待审核状态",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PostMapping
	fun publishProduct(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Valid @RequestBody request: ProductPublishRequest,
	): ApiResponse<ProductPublishResponse> {
		return ApiResponse.success(productService.publishProduct(principal, request))
	}

	@Operation(
		summary = "查询我的发布",
		description = "普通用户分页查询自己的发布，支持按商品状态筛选",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@GetMapping
	fun listMyProducts(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "商品状态")
		@RequestParam(required = false) status: String?,
		@Parameter(description = "页码，默认 1")
		@RequestParam(defaultValue = "1") page: Int,
		@Parameter(description = "每页数量，默认 10")
		@RequestParam(defaultValue = "10") size: Int,
	): ApiResponse<PageResponse<MyProductListItemResponse>> {
		return ApiResponse.success(
			productService.listMyProducts(
				principal = principal,
				status = status,
				page = page,
				size = size,
			),
		)
	}

	@Operation(
		summary = "下架自己发布的商品",
		description = "普通用户下架自己发布且处于已上架状态的商品",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PatchMapping("/{productId}/off-shelf")
	fun offShelfProduct(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "商品 ID", required = true)
		@PathVariable
		productId: Long,
	): ApiResponse<ProductOffShelfResponse> {
		return ApiResponse.success(productService.offShelfProduct(principal, productId))
	}
}
