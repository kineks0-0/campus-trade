package com.campustrade.campus_trade_backend.auth

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import kotlin.test.assertTrue
import tools.jackson.databind.ObjectMapper

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTests {
	@Autowired
	private lateinit var mockMvc: MockMvc

	@Autowired
	private lateinit var objectMapper: ObjectMapper

	@Test
	fun registerCreatesUser(): Unit {
		val username = uniqueUsername()

		mockMvc.perform(
			post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(registerJson(username)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.message").value("success"))
			.andExpect(jsonPath("$.data.username").value(username))
			.andExpect(jsonPath("$.data.nickname").value("张三"))
			.andExpect(jsonPath("$.data.role").value("USER"))
	}

	@Test
	fun registerRejectsDuplicateUsername(): Unit {
		val username = uniqueUsername()
		register(username)

		mockMvc.perform(
			post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(registerJson(username)),
		)
			.andExpect(status().isConflict)
			.andExpect(jsonPath("$.code").value(40901))
			.andExpect(jsonPath("$.message").value("用户名已存在"))
	}

	@Test
	fun loginReturnsToken(): Unit {
		val username = uniqueUsername()
		register(username)

		val response = login(username, "password123")

		response
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.user.username").value(username))
			.andExpect(jsonPath("$.data.token").isString)
	}

	@Test
	fun loginRejectsWrongPassword(): Unit {
		val username = uniqueUsername()
		register(username)

		login(username, "wrong-password")
			.andExpect(status().isUnauthorized)
			.andExpect(jsonPath("$.code").value(40101))
			.andExpect(jsonPath("$.message").value("用户名或密码错误"))
	}

	@Test
	fun meRequiresToken(): Unit {
		mockMvc.perform(get("/api/auth/me"))
			.andExpect(status().isUnauthorized)
			.andExpect(jsonPath("$.code").value(40100))
			.andExpect(jsonPath("$.message").value("未登录或登录已过期"))
	}

	@Test
	fun meReturnsCurrentUserWhenTokenIsValid(): Unit {
		val username = uniqueUsername()
		register(username)
		val token = loginToken(username)

		mockMvc.perform(
			get("/api/auth/me")
				.header(HttpHeaders.AUTHORIZATION, "Bearer $token"),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.username").value(username))
			.andExpect(jsonPath("$.data.role").value("USER"))
	}

	private fun register(username: String): Unit {
		mockMvc.perform(
			post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content(registerJson(username)),
		)
			.andExpect(status().isOk)
	}

	private fun login(username: String, password: String): org.springframework.test.web.servlet.ResultActions {
		return mockMvc.perform(
			post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(
					"""
					{
					  "username": "$username",
					  "password": "$password"
					}
					""".trimIndent(),
				),
		)
	}

	private fun loginToken(username: String): String {
		val content = login(username, "password123")
			.andExpect(status().isOk)
			.andReturn()
			.response
			.contentAsString

		val token = objectMapper.readTree(content).path("data").path("token").asString()
		assertTrue(token.isNotBlank())
		return token
	}

	private fun registerJson(username: String): String {
		return """
			{
			  "username": "$username",
			  "password": "password123",
			  "nickname": "张三"
			}
			""".trimIndent()
	}

	private fun uniqueUsername(): String {
		return "student_${System.nanoTime()}"
	}
}
