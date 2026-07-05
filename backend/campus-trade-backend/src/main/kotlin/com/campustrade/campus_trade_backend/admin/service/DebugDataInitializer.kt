package com.campustrade.campus_trade_backend.admin.service

import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class DebugDataInitializer(
	private val adminDebugService: AdminDebugService,
) {
	@EventListener(ApplicationReadyEvent::class)
	fun initialize(): Unit {
		adminDebugService.ensureDebugAdmin()
	}
}
