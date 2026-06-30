package com.campustrade.campus_trade_backend.product.controller

import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.config.OPEN_API_JWT_SECURITY_SCHEME
import com.campustrade.campus_trade_backend.product.service.ProductImageUploadService
import com.campustrade.campus_trade_backend.product.vo.ProductImageUploadResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@Tag(name = "商品图片", description = "商品图片上传接口")
@RestController
@RequestMapping("/api/files/product-images")
class ProductImageUploadController(
	private val productImageUploadService: ProductImageUploadService,
) {
	@Operation(
		summary = "上传商品图片",
		description = "普通用户上传商品图片，成功后返回可写入商品发布请求的图片访问地址",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
	fun uploadProductImage(
		@Parameter(description = "商品图片文件", required = true)
		@RequestParam("file")
		file: MultipartFile,
	): ApiResponse<ProductImageUploadResponse> {
		return ApiResponse.success(productImageUploadService.uploadProductImage(file))
	}
}
