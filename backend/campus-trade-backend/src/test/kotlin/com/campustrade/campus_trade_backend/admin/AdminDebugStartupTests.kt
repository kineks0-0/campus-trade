package com.campustrade.campus_trade_backend.admin

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest(
	properties = [
		"spring.datasource.url=jdbc:h2:mem:campus_trade_debug_startup;MODE=MySQL;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1",
		"campus-trade.debug.enabled=true",
		"campus-trade.debug.admin.username=debug_startup_admin",
		"campus-trade.debug.admin.password=StartupAdmin@2026",
		"campus-trade.debug.admin.nickname=启动管理员",
	],
)
@AutoConfigureMockMvc
class AdminDebugStartupTests {
	@Autowired
	private lateinit var mockMvc: MockMvc

	@Test
	fun debugEnabledCreatesAdminOnStartup(): Unit {
		mockMvc.perform(
			post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(
					"""
					{
					  "username": "debug_startup_admin",
					  "password": "StartupAdmin@2026"
					}
					""".trimIndent(),
				),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.user.username").value("debug_startup_admin"))
			.andExpect(jsonPath("$.data.user.nickname").value("启动管理员"))
			.andExpect(jsonPath("$.data.user.role").value("ADMIN"))
			.andExpect(jsonPath("$.data.token").isString)
	}
}
