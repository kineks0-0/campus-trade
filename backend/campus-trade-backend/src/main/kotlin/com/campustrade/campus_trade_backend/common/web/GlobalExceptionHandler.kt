package com.campustrade.campus_trade_backend.common.web

import com.campustrade.campus_trade_backend.common.error.BusinessException
import com.campustrade.campus_trade_backend.common.error.ErrorCode
import com.campustrade.campus_trade_backend.common.response.ApiResponse
import com.campustrade.campus_trade_backend.common.response.FieldValidationError
import com.campustrade.campus_trade_backend.common.response.ValidationErrorResponse
import jakarta.validation.ConstraintViolationException
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.validation.FieldError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.multipart.MaxUploadSizeExceededException
import org.springframework.web.multipart.support.MissingServletRequestPartException

@RestControllerAdvice
class GlobalExceptionHandler {
	private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

	@ExceptionHandler(BusinessException::class)
	fun handleBusinessException(exception: BusinessException): ResponseEntity<ApiResponse<Nothing?>> {
		val errorCode = exception.errorCode
		logger.warn("Business exception handled: code={}", errorCode.code)
		return ResponseEntity
			.status(errorCode.httpStatus)
			.body(ApiResponse.error(errorCode))
	}

	@ExceptionHandler(MethodArgumentNotValidException::class)
	fun handleMethodArgumentNotValidException(
		exception: MethodArgumentNotValidException,
	): ResponseEntity<ApiResponse<ValidationErrorResponse>> {
		val fieldErrors = exception.bindingResult.fieldErrors.map(::toFieldValidationError)
		logger.warn("Validation exception handled: code={}", ErrorCode.PARAM_VALIDATION_FAILED.code)
		return validationErrorResponse(fieldErrors)
	}

	@ExceptionHandler(ConstraintViolationException::class)
	fun handleConstraintViolationException(
		exception: ConstraintViolationException,
	): ResponseEntity<ApiResponse<ValidationErrorResponse>> {
		val fieldErrors = exception.constraintViolations.map { violation ->
			FieldValidationError(
				field = violation.propertyPath.toString().substringAfterLast("."),
				message = violation.message ?: ErrorCode.PARAM_VALIDATION_FAILED.message,
			)
		}
		logger.warn("Constraint violation exception handled: code={}", ErrorCode.PARAM_VALIDATION_FAILED.code)
		return validationErrorResponse(fieldErrors)
	}

	@ExceptionHandler(MissingServletRequestParameterException::class)
	fun handleMissingServletRequestParameterException(
		exception: MissingServletRequestParameterException,
	): ResponseEntity<ApiResponse<ValidationErrorResponse>> {
		val fieldErrors = listOf(
			FieldValidationError(
				field = exception.parameterName,
				message = ErrorCode.PARAM_VALIDATION_FAILED.message,
			),
		)
		logger.warn("Missing request parameter exception handled: code={}", ErrorCode.PARAM_VALIDATION_FAILED.code)
		return validationErrorResponse(fieldErrors)
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException::class)
	fun handleMethodArgumentTypeMismatchException(
		exception: MethodArgumentTypeMismatchException,
	): ResponseEntity<ApiResponse<Nothing?>> {
		logger.warn("Request parameter type exception handled: code={}", ErrorCode.REQUEST_PARAM_TYPE_ERROR.code)
		return errorResponse(ErrorCode.REQUEST_PARAM_TYPE_ERROR)
	}

	@ExceptionHandler(HttpMessageNotReadableException::class)
	fun handleHttpMessageNotReadableException(
		exception: HttpMessageNotReadableException,
	): ResponseEntity<ApiResponse<Nothing?>> {
		logger.warn("Request body format exception handled: code={}", ErrorCode.REQUEST_BODY_FORMAT_ERROR.code)
		return errorResponse(ErrorCode.REQUEST_BODY_FORMAT_ERROR)
	}

	@ExceptionHandler(MaxUploadSizeExceededException::class)
	fun handleMaxUploadSizeExceededException(
		exception: MaxUploadSizeExceededException,
	): ResponseEntity<ApiResponse<Nothing?>> {
		logger.warn("File size exception handled: code={}", ErrorCode.FILE_SIZE_EXCEEDED.code)
		return errorResponse(ErrorCode.FILE_SIZE_EXCEEDED)
	}

	@ExceptionHandler(MissingServletRequestPartException::class)
	fun handleMissingServletRequestPartException(
		exception: MissingServletRequestPartException,
	): ResponseEntity<ApiResponse<Nothing?>> {
		logger.warn("Missing file part exception handled: code={}", ErrorCode.FILE_REQUIRED.code)
		return errorResponse(ErrorCode.FILE_REQUIRED)
	}

	@ExceptionHandler(Exception::class)
	fun handleException(exception: Exception): ResponseEntity<ApiResponse<Nothing?>> {
		logger.error("Unhandled server error", exception)
		return errorResponse(ErrorCode.INTERNAL_SERVER_ERROR)
	}

	private fun toFieldValidationError(fieldError: FieldError): FieldValidationError {
		return FieldValidationError(
			field = fieldError.field,
			message = fieldError.defaultMessage ?: ErrorCode.PARAM_VALIDATION_FAILED.message,
		)
	}

	private fun validationErrorResponse(
		fieldErrors: List<FieldValidationError>,
	): ResponseEntity<ApiResponse<ValidationErrorResponse>> {
		val errorCode = ErrorCode.PARAM_VALIDATION_FAILED
		return ResponseEntity
			.status(errorCode.httpStatus)
			.body(ApiResponse.error(errorCode, ValidationErrorResponse(fieldErrors)))
	}

	private fun errorResponse(errorCode: ErrorCode): ResponseEntity<ApiResponse<Nothing?>> {
		return ResponseEntity
			.status(errorCode.httpStatus)
			.body(ApiResponse.error(errorCode))
	}
}
