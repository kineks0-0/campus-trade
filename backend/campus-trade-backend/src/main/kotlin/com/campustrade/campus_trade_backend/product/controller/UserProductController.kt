package com.campustrade.campus_trade_backend.product.controller

import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.product.dto.ProductPublishRequest
import com.campustrade.campus_trade_backend.product.service.ProductService
import com.campustrade.campus_trade_backend.product.vo.MyProductListItemResponse
import com.campustrade.campus_trade_backend.product.vo.ProductOffShelfResponse
import com.campustrade.campus_trade_backend.product.vo.ProductPublishResponse
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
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

@RestController
@RequestMapping("/api/user/products")
class UserProductController(
	private val productService: ProductService,
) {
	@PostMapping
	fun publishProduct(
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Valid @RequestBody request: ProductPublishRequest,
	): ApiResponse<ProductPublishResponse> {
		return ApiResponse.success(productService.publishProduct(principal, request))
	}

	@GetMapping
	fun listMyProducts(
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@RequestParam(required = false) status: String?,
		@RequestParam(defaultValue = "1") page: Int,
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

	@PatchMapping("/{productId}/off-shelf")
	fun offShelfProduct(
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@PathVariable productId: Long,
	): ApiResponse<ProductOffShelfResponse> {
		return ApiResponse.success(productService.offShelfProduct(principal, productId))
	}
}
