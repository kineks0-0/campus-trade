package com.campustrade.campus_trade_backend.config

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentationTests {
	@Autowired
	private lateinit var mockMvc: MockMvc

	@Test
	fun openApiDocsArePublicAndDescribeImplementedApis(): Unit {
		mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.openapi").isString)
			.andExpect(jsonPath("$.info.title").value("CampusTrade API"))
			.andExpect(jsonPath("$.paths['/api/auth/register'].post.summary").value("注册账号"))
			.andExpect(jsonPath("$.paths['/api/user/products'].post.summary").value("发布商品"))
			.andExpect(jsonPath("$.paths['/api/admin/products/pending-review'].get.summary").value("查询待审核商品"))
			.andExpect(jsonPath("$.paths['/api/admin/products/{productId}/approve'].patch.summary").value("通过商品审核"))
			.andExpect(jsonPath("$.components.securitySchemes['bearer-jwt'].type").value("http"))
			.andExpect(jsonPath("$.components.securitySchemes['bearer-jwt'].scheme").value("bearer"))
	}
}
