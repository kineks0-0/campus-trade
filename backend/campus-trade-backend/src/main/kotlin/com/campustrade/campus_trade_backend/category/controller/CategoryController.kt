package com.campustrade.campus_trade_backend.category.controller

import com.campustrade.campus_trade_backend.category.dto.CategoryEnabledRequest
import com.campustrade.campus_trade_backend.category.dto.CategorySaveRequest
import com.campustrade.campus_trade_backend.category.service.CategoryService
import com.campustrade.campus_trade_backend.category.vo.AdminCategoryResponse
import com.campustrade.campus_trade_backend.category.vo.CategoryEnabledResponse
import com.campustrade.campus_trade_backend.category.vo.CategoryIdResponse
import com.campustrade.campus_trade_backend.category.vo.PublicCategoryResponse
import com.campustrade.campus_trade_backend.common.response.ApiResponse
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
class CategoryController(
	private val categoryService: CategoryService,
) {
	@GetMapping("/api/categories")
	fun listEnabledCategories(): ApiResponse<List<PublicCategoryResponse>> {
		return ApiResponse.success(categoryService.listEnabledCategories())
	}

	@GetMapping("/api/admin/categories")
	fun listAdminCategories(): ApiResponse<List<AdminCategoryResponse>> {
		return ApiResponse.success(categoryService.listAdminCategories())
	}

	@PostMapping("/api/admin/categories")
	fun createCategory(@Valid @RequestBody request: CategorySaveRequest): ApiResponse<CategoryIdResponse> {
		return ApiResponse.success(categoryService.createCategory(request))
	}

	@PutMapping("/api/admin/categories/{categoryId}")
	fun updateCategory(
		@PathVariable categoryId: Long,
		@Valid @RequestBody request: CategorySaveRequest,
	): ApiResponse<CategoryIdResponse> {
		return ApiResponse.success(categoryService.updateCategory(categoryId, request))
	}

	@PatchMapping("/api/admin/categories/{categoryId}/enabled")
	fun updateEnabled(
		@PathVariable categoryId: Long,
		@Valid @RequestBody request: CategoryEnabledRequest,
	): ApiResponse<CategoryEnabledResponse> {
		return ApiResponse.success(categoryService.updateEnabled(categoryId, request))
	}
}
