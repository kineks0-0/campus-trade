package com.campustrade.campus_trade_backend.common

import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.common.response.PageResponse
import com.campustrade.campus_trade_backend.common.web.GlobalExceptionHandler
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CommonInfrastructureTests {
	@Test
	fun apiResponseSuccessUsesStandardContract(): Unit {
		val response = ApiResponse.success(mapOf("id" to 1))

		assertEquals(0, response.code)
		assertEquals("success", response.message)
		assertEquals(mapOf("id" to 1), response.data)
	}

	@Test
	fun apiResponseErrorUsesErrorCodeContract(): Unit {
		val response = ApiResponse.error(ErrorCode.PRODUCT_NOT_FOUND)

		assertEquals(43000, response.code)
		assertEquals("商品不存在", response.message)
		assertNull(response.data)
	}

	@Test
	fun pageResponseCalculatesPageCount(): Unit {
		val response = PageResponse.of(records = listOf("a", "b"), total = 21, page = 2, size = 10)

		assertEquals(listOf("a", "b"), response.records)
		assertEquals(21, response.total)
		assertEquals(2, response.page)
		assertEquals(10, response.size)
		assertEquals(3, response.pages)
	}

	@Test
	fun businessExceptionHandlerUsesMappedHttpStatus(): Unit {
		val handler = GlobalExceptionHandler()
		val response = handler.handleBusinessException(BusinessException(ErrorCode.PRODUCT_NOT_FOUND))

		assertEquals(HttpStatus.NOT_FOUND, response.statusCode)
		assertEquals(43000, response.body?.code)
		assertEquals("商品不存在", response.body?.message)
		assertNull(response.body?.data)
	}
}
