package com.campustrade.campus_trade_backend.config

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
@EnableConfigurationProperties(ProductImageUploadProperties::class)
class StaticResourceConfig(
	private val productImageUploadProperties: ProductImageUploadProperties,
) : WebMvcConfigurer {
	override fun addResourceHandlers(registry: ResourceHandlerRegistry): Unit {
		registry
			.addResourceHandler("${productImageUploadProperties.normalizedUrlPrefix()}/**")
			.addResourceLocations(productImageUploadProperties.resourceLocation())
	}
}
