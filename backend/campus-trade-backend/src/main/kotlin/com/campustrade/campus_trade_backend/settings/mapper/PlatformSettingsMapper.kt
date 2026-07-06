package com.campustrade.campus_trade_backend.settings.mapper

import com.baomidou.mybatisplus.core.mapper.BaseMapper
import com.campustrade.campus_trade_backend.settings.entity.PlatformSettingsEntity
import org.apache.ibatis.annotations.Mapper

@Mapper
interface PlatformSettingsMapper : BaseMapper<PlatformSettingsEntity>
