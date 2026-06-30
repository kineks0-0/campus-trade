package com.campustrade.campus_trade_backend.common.response

data class PageResponse<T>(
	val records: List<T>,
	val total: Long,
	val page: Int,
	val size: Int,
	val pages: Long,
) {
	companion object {
		fun <T> of(records: List<T>, total: Long, page: Int, size: Int): PageResponse<T> {
			val pages = if (size <= 0 || total <= 0) {
				0
			} else {
				(total + size - 1) / size
			}

			return PageResponse(
				records = records,
				total = total,
				page = page,
				size = size,
				pages = pages,
			)
		}
	}
}
