package com.campustrade.campus_trade_backend.common.error

class BusinessException(
	val errorCode: ErrorCode,
) : RuntimeException(errorCode.message)
