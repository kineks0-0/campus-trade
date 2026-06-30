package com.campustrade.campus_trade_backend.product.service

import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.config.ProductImageUploadProperties
import com.campustrade.campus_trade_backend.product.vo.ProductImageUploadResponse
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile

@Service
class ProductImageUploadService(
	private val productImageUploadProperties: ProductImageUploadProperties,
) {
	private val logger = LoggerFactory.getLogger(ProductImageUploadService::class.java)

	fun uploadProductImage(file: MultipartFile): ProductImageUploadResponse {
		validateFile(file)

		val extension = requireNotNull(extractExtension(file.originalFilename))
		val dateDirectory = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
		val fileName = "${UUID.randomUUID()}.$extension"
		val targetDirectory = productImageUploadProperties.resolvedStoragePath().resolve(dateDirectory)
		val targetPath = targetDirectory.resolve(fileName).normalize()

		saveFile(file = file, targetDirectory = targetDirectory, targetPath = targetPath)

		return ProductImageUploadResponse(
			imageUrl = "${productImageUploadProperties.normalizedUrlPrefix()}/$dateDirectory/$fileName",
		)
	}

	private fun validateFile(file: MultipartFile): Unit {
		if (file.isEmpty) {
			throw BusinessException(ErrorCode.FILE_REQUIRED)
		}
		if (file.size > productImageUploadProperties.maxSize.toBytes()) {
			throw BusinessException(ErrorCode.FILE_SIZE_EXCEEDED)
		}

		val extension = extractExtension(file.originalFilename)
		if (extension == null || extension !in normalizedAllowedExtensions()) {
			throw BusinessException(ErrorCode.FILE_TYPE_NOT_SUPPORTED)
		}
	}

	private fun extractExtension(originalFilename: String?): String? {
		val filename = originalFilename?.trim()
		if (filename.isNullOrEmpty() || !filename.contains(".")) {
			return null
		}

		return filename.substringAfterLast(".").lowercase()
	}

	private fun normalizedAllowedExtensions(): Set<String> {
		return productImageUploadProperties.allowedExtensions.map { extension -> extension.lowercase() }.toSet()
	}

	private fun saveFile(
		file: MultipartFile,
		targetDirectory: Path,
		targetPath: Path,
	): Unit {
		try {
			Files.createDirectories(targetDirectory)
			file.inputStream.use { inputStream ->
				Files.copy(inputStream, targetPath)
			}
		} catch (exception: IOException) {
			logger.error("Product image upload failed", exception)
			throw BusinessException(ErrorCode.FILE_UPLOAD_FAILED)
		}
	}
}
