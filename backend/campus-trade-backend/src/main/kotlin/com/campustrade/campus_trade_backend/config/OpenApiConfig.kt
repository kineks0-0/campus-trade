package com.campustrade.campus_trade_backend.config

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

const val OPEN_API_JWT_SECURITY_SCHEME: String = "bearer-jwt"

@Configuration
class OpenApiConfig {
	@Bean
	fun campusTradeOpenAPI(): OpenAPI {
		return OpenAPI()
			.info(
				Info()
					.title("CampusTrade API")
					.version("v1")
					.description("CampusTrade 后端接口文档"),
			)
			.components(
				Components()
					.addSecuritySchemes(
						OPEN_API_JWT_SECURITY_SCHEME,
						SecurityScheme()
							.type(SecurityScheme.Type.HTTP)
							.scheme("bearer")
							.bearerFormat("JWT"),
					),
			)
	}
}
