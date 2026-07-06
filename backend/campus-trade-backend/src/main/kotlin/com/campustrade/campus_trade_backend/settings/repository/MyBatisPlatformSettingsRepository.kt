package com.campustrade.campus_trade_backend.settings.repository

import com.campustrade.campus_trade_backend.settings.domain.PlatformSettings
import com.campustrade.campus_trade_backend.settings.entity.PlatformSettingsEntity
import com.campustrade.campus_trade_backend.settings.mapper.PlatformSettingsMapper
import org.springframework.stereotype.Repository

@Repository
class MyBatisPlatformSettingsRepository(
	private val platformSettingsMapper: PlatformSettingsMapper,
) : PlatformSettingsRepository {
	override fun find(): PlatformSettings? {
		return platformSettingsMapper.selectById(PlatformSettingsEntity.DEFAULT_ID)?.toDomain()
	}

	override fun save(settings: PlatformSettings): PlatformSettings {
		val entity = PlatformSettingsEntity.fromDomain(settings)
		val exists = platformSettingsMapper.selectById(settings.id) != null
		if (exists) {
			platformSettingsMapper.updateById(entity)
		} else {
			platformSettingsMapper.insert(entity)
		}

		return settings
	}
}
