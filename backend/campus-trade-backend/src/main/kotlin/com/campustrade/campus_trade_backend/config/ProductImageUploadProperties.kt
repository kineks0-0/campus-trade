package com.campustrade.campus_trade_backend.config

import java.nio.file.Path
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.util.unit.DataSize

@ConfigurationProperties(prefix = "campus-trade.upload.product-image")
class ProductImageUploadProperties {
	var storagePath: String = "D:/campus-trade/uploads/products"
	var urlPrefix: String = "/uploads/products"
	var maxSize: DataSize = DataSize.ofKilobytes(2560)
	var allowedExtensions: List<String> = listOf("jpg", "png", "webp")

	fun resolvedStoragePath(): Path {
		return Path.of(storagePath).toAbsolutePath().normalize()
	}

	fun normalizedUrlPrefix(): String {
		val trimmedPrefix = urlPrefix.trim().trimEnd('/')
		if (trimmedPrefix.startsWith("/")) {
			return trimmedPrefix
		}

		return "/$trimmedPrefix"
	}

	fun resourceLocation(): String {
		val storageUri = resolvedStoragePath().toUri().toString()
		if (storageUri.endsWith("/")) {
			return storageUri
		}

		return "$storageUri/"
	}
}
