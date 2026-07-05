package com.campustrade.campus_trade_backend.message.controller

import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.config.OPEN_API_JWT_SECURITY_SCHEME
import com.campustrade.campus_trade_backend.message.dto.ProductMessageCreateRequest
import com.campustrade.campus_trade_backend.message.service.ProductMessageService
import com.campustrade.campus_trade_backend.message.vo.ProductMessageCreateResponse
import com.campustrade.campus_trade_backend.message.vo.ProductMessageListItemResponse
import com.campustrade.campus_trade_backend.security.AuthenticatedUserPrincipal
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@Tag(name = "商品留言", description = "商品留言查询和发表接口")
@RestController
@RequestMapping("/api/products/{productId}/messages")
class ProductMessageController(
	private val productMessageService: ProductMessageService,
) {
	@Operation(
		summary = "查询商品留言",
		description = "公开分页查询已上架商品的留言列表",
	)
	@GetMapping
	fun listProductMessages(
		@Parameter(description = "商品 ID", required = true)
		@PathVariable
		productId: Long,
		@Parameter(description = "页码，默认 1")
		@RequestParam(defaultValue = "1") page: Int,
		@Parameter(description = "每页数量，默认 10")
		@RequestParam(defaultValue = "10") size: Int,
	): ApiResponse<PageResponse<ProductMessageListItemResponse>> {
		return ApiResponse.success(
			productMessageService.listProductMessages(
				productId = productId,
				page = page,
				size = size,
			),
		)
	}

	@Operation(
		summary = "发表商品留言",
		description = "普通用户在已上架商品详情下发表留言",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PostMapping
	fun createProductMessage(
		@Parameter(hidden = true)
		@AuthenticationPrincipal principal: AuthenticatedUserPrincipal?,
		@Parameter(description = "商品 ID", required = true)
		@PathVariable
		productId: Long,
		@Valid @RequestBody request: ProductMessageCreateRequest,
	): ApiResponse<ProductMessageCreateResponse> {
		return ApiResponse.success(
			productMessageService.createProductMessage(
				principal = principal,
				productId = productId,
				request = request,
			),
		)
	}
}
