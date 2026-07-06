package com.campustrade.campus_trade_backend.settings.repository

import com.campustrade.campus_trade_backend.settings.domain.PlatformSettings

interface PlatformSettingsRepository {
	fun find(): PlatformSettings?

	fun save(settings: PlatformSettings): PlatformSettings
}
