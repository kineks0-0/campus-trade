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
			.andExpect(jsonPath("$.paths['/api/products'].get.summary").value("查询已上架商品列表"))
			.andExpect(jsonPath("$.paths['/api/products/{productId}'].get.summary").value("查询商品详情"))
			.andExpect(jsonPath("$.paths['/api/products/{productId}/messages'].get.summary").value("查询商品留言"))
			.andExpect(jsonPath("$.paths['/api/products/{productId}/messages'].post.summary").value("发表商品留言"))
			.andExpect(jsonPath("$.paths['/api/user/favorites'].get.summary").value("查询我的收藏"))
			.andExpect(jsonPath("$.paths['/api/user/favorites/{productId}'].post.summary").value("收藏商品"))
			.andExpect(jsonPath("$.paths['/api/user/favorites/{productId}'].delete.summary").value("取消收藏"))
			.andExpect(jsonPath("$.paths['/api/user/trade-appointments'].post.summary").value("发起交易预约"))
			.andExpect(jsonPath("$.paths['/api/user/trade-appointments'].get.summary").value("查询我的交易预约"))
			.andExpect(jsonPath("$.paths['/api/user/trade-appointments/{appointmentId}/confirm'].patch.summary").value("确认交易预约"))
			.andExpect(jsonPath("$.paths['/api/user/trade-appointments/{appointmentId}/cancel'].patch.summary").value("取消交易预约"))
			.andExpect(jsonPath("$.paths['/api/user/trade-appointments/{appointmentId}/complete'].patch.summary").value("确认交易完成"))
			.andExpect(jsonPath("$.paths['/api/admin/users'].get.summary").value("查询用户列表"))
			.andExpect(jsonPath("$.paths['/api/admin/statistics/overview'].get.summary").value("查询后台基础统计"))
			.andExpect(jsonPath("$.paths['/api/admin/settings'].get.summary").value("查询平台设置"))
			.andExpect(jsonPath("$.paths['/api/admin/settings'].put.summary").value("更新平台设置"))
			.andExpect(jsonPath("$.paths['/api/admin/debug/status'].get.summary").value("查询调试状态"))
			.andExpect(jsonPath("$.paths['/api/admin/debug/seed'].post.summary").value("填充演示数据"))
			.andExpect(jsonPath("$.paths['/api/user/products'].post.summary").value("发布商品"))
			.andExpect(jsonPath("$.paths['/api/admin/products/pending-review'].get.summary").value("查询待审核商品"))
			.andExpect(jsonPath("$.paths['/api/admin/products/{productId}/approve'].patch.summary").value("通过商品审核"))
			.andExpect(jsonPath("$.components.securitySchemes['bearer-jwt'].type").value("http"))
			.andExpect(jsonPath("$.components.securitySchemes['bearer-jwt'].scheme").value("bearer"))
	}
}
