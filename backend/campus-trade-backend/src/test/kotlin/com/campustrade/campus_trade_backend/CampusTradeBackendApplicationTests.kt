package com.campustrade.campus_trade_backend

import com.campustrade.campus_trade_backend.common.web.GlobalExceptionHandler
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import kotlin.test.assertNotNull

@SpringBootTest
class CampusTradeBackendApplicationTests {
	@Autowired
	private lateinit var globalExceptionHandler: GlobalExceptionHandler

	@Test
	fun contextLoads(): Unit {
		assertNotNull(globalExceptionHandler)
	}

}
