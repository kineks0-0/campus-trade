package com.campustrade.campus_trade_backend.category.controller

import com.campustrade.campus_trade_backend.category.dto.CategoryEnabledRequest
import com.campustrade.campus_trade_backend.category.dto.CategorySaveRequest
import com.campustrade.campus_trade_backend.category.service.CategoryService
import com.campustrade.campus_trade_backend.category.vo.AdminCategoryResponse
import com.campustrade.campus_trade_backend.category.vo.CategoryEnabledResponse
import com.campustrade.campus_trade_backend.category.vo.CategoryIdResponse
import com.campustrade.campus_trade_backend.category.vo.PublicCategoryResponse
import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.config.OPEN_API_JWT_SECURITY_SCHEME
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@Tag(name = "商品分类", description = "公开分类查询和管理员分类管理接口")
@RestController
class CategoryController(
	private val categoryService: CategoryService,
) {
	@Operation(summary = "查询启用分类列表", description = "公开查询启用的商品分类列表")
	@GetMapping("/api/categories")
	fun listEnabledCategories(): ApiResponse<List<PublicCategoryResponse>> {
		return ApiResponse.success(categoryService.listEnabledCategories())
	}

	@Operation(
		summary = "查询后台分类列表",
		description = "管理员查询全部商品分类列表",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@GetMapping("/api/admin/categories")
	fun listAdminCategories(): ApiResponse<List<AdminCategoryResponse>> {
		return ApiResponse.success(categoryService.listAdminCategories())
	}

	@Operation(
		summary = "新增分类",
		description = "管理员新增商品分类，新增分类默认启用",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PostMapping("/api/admin/categories")
	fun createCategory(@Valid @RequestBody request: CategorySaveRequest): ApiResponse<CategoryIdResponse> {
		return ApiResponse.success(categoryService.createCategory(request))
	}

	@Operation(
		summary = "编辑分类",
		description = "管理员编辑商品分类名称和排序值",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PutMapping("/api/admin/categories/{categoryId}")
	fun updateCategory(
		@Parameter(description = "商品分类 ID", required = true)
		@PathVariable
		categoryId: Long,
		@Valid @RequestBody request: CategorySaveRequest,
	): ApiResponse<CategoryIdResponse> {
		return ApiResponse.success(categoryService.updateCategory(categoryId, request))
	}

	@Operation(
		summary = "设置分类启用状态",
		description = "管理员设置商品分类是否启用",
		security = [SecurityRequirement(name = OPEN_API_JWT_SECURITY_SCHEME)],
	)
	@PatchMapping("/api/admin/categories/{categoryId}/enabled")
	fun updateEnabled(
		@Parameter(description = "商品分类 ID", required = true)
		@PathVariable
		categoryId: Long,
		@Valid @RequestBody request: CategoryEnabledRequest,
	): ApiResponse<CategoryEnabledResponse> {
		return ApiResponse.success(categoryService.updateEnabled(categoryId, request))
	}
}
