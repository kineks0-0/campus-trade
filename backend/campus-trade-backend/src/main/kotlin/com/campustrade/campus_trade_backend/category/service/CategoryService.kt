package com.campustrade.campus_trade_backend.category.service

import com.campustrade.campus_trade_backend.category.domain.ProductCategory
import com.campustrade.campus_trade_backend.category.dto.CategoryEnabledRequest
import com.campustrade.campus_trade_backend.category.dto.CategorySaveRequest
import com.campustrade.campus_trade_backend.category.repository.ProductCategoryRepository
import com.campustrade.campus_trade_backend.category.vo.AdminCategoryResponse
import com.campustrade.campus_trade_backend.category.vo.CategoryEnabledResponse
import com.campustrade.campus_trade_backend.category.vo.CategoryIdResponse
import com.campustrade.campus_trade_backend.category.vo.PublicCategoryResponse
import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import java.time.LocalDateTime
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CategoryService(
	private val productCategoryRepository: ProductCategoryRepository,
) {
	@Transactional(readOnly = true)
	fun listEnabledCategories(): List<PublicCategoryResponse> {
		return productCategoryRepository.findEnabledCategories().map(PublicCategoryResponse::from)
	}

	@Transactional(readOnly = true)
	fun listAdminCategories(): List<AdminCategoryResponse> {
		return productCategoryRepository.findAllCategories().map(AdminCategoryResponse::from)
	}

	@Transactional
	fun createCategory(request: CategorySaveRequest): CategoryIdResponse {
		val name = normalizeName(request.name)
		if (productCategoryRepository.existsByName(name)) {
			throw BusinessException(ErrorCode.PRODUCT_CATEGORY_NAME_EXISTS)
		}

		val category = productCategoryRepository.saveNew(
			name = name,
			sortOrder = requireNotNull(request.sortOrder),
			now = LocalDateTime.now(),
		)
		return CategoryIdResponse(category.id)
	}

	@Transactional
	fun updateCategory(categoryId: Long, request: CategorySaveRequest): CategoryIdResponse {
		val category = findCategory(categoryId)
		val name = normalizeName(request.name)
		if (productCategoryRepository.existsByNameExcludingId(name, categoryId)) {
			throw BusinessException(ErrorCode.PRODUCT_CATEGORY_NAME_EXISTS)
		}

		val updatedCategory = category.copy(
			name = name,
			sortOrder = requireNotNull(request.sortOrder),
			updatedAt = LocalDateTime.now(),
		)
		productCategoryRepository.update(updatedCategory)
		return CategoryIdResponse(categoryId)
	}

	@Transactional
	fun updateEnabled(categoryId: Long, request: CategoryEnabledRequest): CategoryEnabledResponse {
		val category = findCategory(categoryId)
		val enabled = requireNotNull(request.enabled)
		val updatedCategory = category.copy(
			enabled = enabled,
			updatedAt = LocalDateTime.now(),
		)

		productCategoryRepository.update(updatedCategory)
		return CategoryEnabledResponse(
			id = categoryId,
			enabled = enabled,
		)
	}

	private fun findCategory(categoryId: Long): ProductCategory {
		return productCategoryRepository.findById(categoryId)
			?: throw BusinessException(ErrorCode.PRODUCT_CATEGORY_NOT_FOUND)
	}

	private fun normalizeName(name: String): String {
		return name.trim()
	}
}
