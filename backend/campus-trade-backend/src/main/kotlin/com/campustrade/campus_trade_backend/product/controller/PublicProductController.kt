package com.campustrade.campus_trade_backend.product.controller

import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.product.service.PublicProductService
import com.campustrade.campus_trade_backend.product.vo.PublicProductDetailResponse
import com.campustrade.campus_trade_backend.product.vo.PublicProductListItemResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import java.math.BigDecimal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@Tag(name = "商品浏览", description = "公开商品浏览和搜索接口")
@RestController
@RequestMapping("/api/products")
class PublicProductController(
	private val publicProductService: PublicProductService,
) {
	@Operation(
		summary = "查询已上架商品列表",
		description = "公开分页查询已上架商品，支持按标题关键词、分类和价格区间筛选",
	)
	@GetMapping
	fun listOnShelfProducts(
		@Parameter(description = "商品标题关键词")
		@RequestParam(required = false) keyword: String?,
		@Parameter(description = "商品分类 ID")
		@RequestParam(required = false) categoryId: Long?,
		@Parameter(description = "最低价格")
		@RequestParam(required = false) minPrice: BigDecimal?,
		@Parameter(description = "最高价格")
		@RequestParam(required = false) maxPrice: BigDecimal?,
		@Parameter(description = "页码，默认 1")
		@RequestParam(defaultValue = "1") page: Int,
		@Parameter(description = "每页数量，默认 10")
		@RequestParam(defaultValue = "10") size: Int,
	): ApiResponse<PageResponse<PublicProductListItemResponse>> {
		return ApiResponse.success(
			publicProductService.listOnShelfProducts(
				keyword = keyword,
				categoryId = categoryId,
				minPrice = minPrice,
				maxPrice = maxPrice,
				page = page,
				size = size,
			),
		)
	}

	@Operation(
		summary = "查询商品详情",
		description = "公开查询已上架商品详情",
	)
	@GetMapping("/{productId}")
	fun getOnShelfProductDetail(
		@Parameter(description = "商品 ID", required = true)
		@PathVariable
		productId: Long,
	): ApiResponse<PublicProductDetailResponse> {
		return ApiResponse.success(publicProductService.getOnShelfProductDetail(productId))
	}
}
