package com.campustrade.campus_trade_backend.common.response

import com.campustrade.campus_trade_backend.common.error.ErrorCode

data class ApiResponse<T>(
	val code: Int,
	val message: String,
	val data: T?,
) {
	companion object {
		private const val SUCCESS_CODE: Int = 0
		private const val SUCCESS_MESSAGE: String = "success"

		fun success(): ApiResponse<Nothing?> {
			return ApiResponse(SUCCESS_CODE, SUCCESS_MESSAGE, null)
		}

		fun <T> success(data: T): ApiResponse<T> {
			return ApiResponse(SUCCESS_CODE, SUCCESS_MESSAGE, data)
		}

		fun error(errorCode: ErrorCode): ApiResponse<Nothing?> {
			return ApiResponse(errorCode.code, errorCode.message, null)
		}

		fun <T> error(errorCode: ErrorCode, data: T): ApiResponse<T> {
			return ApiResponse(errorCode.code, errorCode.message, data)
		}
	}
}
