package com.campustrade.campus_trade_backend.product

import com.campustrade.campus_trade_backend.auth.service.JwtTokenService
import com.campustrade.campus_trade_backend.user.domain.UserAccount
import com.campustrade.campus_trade_backend.user.enums.UserRole
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDateTime
import java.util.Comparator
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import org.hamcrest.Matchers.endsWith
import org.hamcrest.Matchers.startsWith
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.content
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class ProductImageUploadControllerTests {
	@Autowired
	private lateinit var mockMvc: MockMvc

	@Autowired
	private lateinit var jwtTokenService: JwtTokenService

	@BeforeEach
	fun cleanUploadRoot(): Unit {
		cleanDirectory(uploadRoot)
	}

	@Test
	fun uploadProductImageSavesFileAndReturnsUrl(): Unit {
		val content = "image-content".toByteArray()

		mockMvc.perform(
			multipart("/api/files/product-images")
				.file(MockMultipartFile("file", "cover.jpg", MediaType.IMAGE_JPEG_VALUE, content))
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))
			.andExpect(jsonPath("$.data.imageUrl", startsWith("/uploads/products/")))
			.andExpect(jsonPath("$.data.imageUrl", endsWith(".jpg")))

		val uploadedFiles = uploadedFiles()
		assertEquals(1, uploadedFiles.size)
		assertContentEquals(content, Files.readAllBytes(uploadedFiles.first()))

		mockMvc.perform(get(uploadUrlFor(uploadedFiles.first())))
			.andExpect(status().isOk)
			.andExpect(content().bytes(content))
	}

	@Test
	fun uploadProductImageRejectsUnsupportedExtension(): Unit {
		mockMvc.perform(
			multipart("/api/files/product-images")
				.file(MockMultipartFile("file", "cover.gif", "image/gif", "image-content".toByteArray()))
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.code").value(46001))
			.andExpect(jsonPath("$.message").value("文件类型不支持"))
	}

	@Test
	fun uploadProductImageAcceptsMaxSizeFile(): Unit {
		val maxSizeContent = ByteArray(MAX_FILE_SIZE_BYTES) { 1 }

		mockMvc.perform(
			multipart("/api/files/product-images")
				.file(MockMultipartFile("file", "max.webp", "image/webp", maxSizeContent))
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isOk)
			.andExpect(jsonPath("$.code").value(0))

		val uploadedFiles = uploadedFiles()
		assertEquals(1, uploadedFiles.size)
		assertEquals(MAX_FILE_SIZE_BYTES.toLong(), Files.size(uploadedFiles.first()))
	}

	@Test
	fun uploadProductImageRejectsExceededSize(): Unit {
		val oversizedContent = ByteArray(MAX_FILE_SIZE_BYTES + 1) { 1 }

		mockMvc.perform(
			multipart("/api/files/product-images")
				.file(MockMultipartFile("file", "large.png", MediaType.IMAGE_PNG_VALUE, oversizedContent))
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.code").value(46002))
			.andExpect(jsonPath("$.message").value("文件大小超过限制"))
	}

	@Test
	fun uploadProductImageRejectsEmptyFile(): Unit {
		mockMvc.perform(
			multipart("/api/files/product-images")
				.file(MockMultipartFile("file", "empty.webp", "image/webp", ByteArray(0)))
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.code").value(46003))
			.andExpect(jsonPath("$.message").value("文件不能为空"))
	}

	@Test
	fun uploadProductImageRejectsMissingFile(): Unit {
		mockMvc.perform(
			multipart("/api/files/product-images")
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.USER, USER_ID)),
		)
			.andExpect(status().isBadRequest)
			.andExpect(jsonPath("$.code").value(46003))
			.andExpect(jsonPath("$.message").value("文件不能为空"))
	}

	@Test
	fun uploadProductImageRejectsAdminRole(): Unit {
		mockMvc.perform(
			multipart("/api/files/product-images")
				.file(MockMultipartFile("file", "cover.jpg", MediaType.IMAGE_JPEG_VALUE, "image-content".toByteArray()))
				.header(HttpHeaders.AUTHORIZATION, bearerToken(UserRole.ADMIN, ADMIN_ID)),
		)
			.andExpect(status().isForbidden)
			.andExpect(jsonPath("$.code").value(40300))
			.andExpect(jsonPath("$.message").value("无权限访问"))
	}

	private fun bearerToken(role: UserRole, userId: Long): String {
		return "Bearer ${jwtTokenService.generateToken(testUser(role = role, userId = userId))}"
	}

	private fun testUser(role: UserRole, userId: Long): UserAccount {
		return UserAccount(
			id = userId,
			username = role.name.lowercase(),
			passwordHash = "unused",
			nickname = role.name,
			role = role,
			createdAt = LocalDateTime.now(),
			updatedAt = LocalDateTime.now(),
		)
	}

	private fun uploadedFiles(): List<Path> {
		Files.walk(uploadRoot).use { paths ->
			return paths
				.filter { path -> Files.isRegularFile(path) }
				.toList()
		}
	}

	private fun uploadUrlFor(path: Path): String {
		val relativePath = uploadRoot.relativize(path).toString().replace('\\', '/')
		return "/uploads/products/$relativePath"
	}

	private companion object {
		private const val USER_ID: Long = 1001
		private const val ADMIN_ID: Long = 9001
		private const val MAX_FILE_SIZE_BYTES: Int = 5 * 1024 * 1024
		private val uploadRoot: Path = Files.createTempDirectory("campus-trade-product-images-test")

		@JvmStatic
		@DynamicPropertySource
		fun registerUploadProperties(registry: DynamicPropertyRegistry): Unit {
			registry.add("campus-trade.upload.product-image.storage-path") { uploadRoot.toString() }
		}

		@JvmStatic
		@AfterAll
		fun deleteUploadRoot(): Unit {
			cleanDirectory(uploadRoot)
			Files.deleteIfExists(uploadRoot)
		}

		private fun cleanDirectory(path: Path): Unit {
			if (!Files.exists(path)) {
				Files.createDirectories(path)
				return
			}

			Files.walk(path).use { paths ->
				paths
					.sorted(Comparator.reverseOrder())
					.filter { currentPath -> currentPath != path }
					.forEach { currentPath -> Files.deleteIfExists(currentPath) }
			}
		}
	}
}
