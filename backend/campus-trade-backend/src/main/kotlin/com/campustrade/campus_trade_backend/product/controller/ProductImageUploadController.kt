package com.campustrade.campus_trade_backend.product.controller

import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.product.service.ProductImageUploadService
import com.campustrade.campus_trade_backend.product.vo.ProductImageUploadResponse
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/files/product-images")
class ProductImageUploadController(
	private val productImageUploadService: ProductImageUploadService,
) {
	@PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
	fun uploadProductImage(
		@RequestParam("file") file: MultipartFile,
	): ApiResponse<ProductImageUploadResponse> {
		return ApiResponse.success(productImageUploadService.uploadProductImage(file))
	}
}
