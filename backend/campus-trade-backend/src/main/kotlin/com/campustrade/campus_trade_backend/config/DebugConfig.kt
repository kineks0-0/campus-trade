package com.campustrade.campus_trade_backend.config

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@EnableConfigurationProperties(DebugProperties::class)
class DebugConfig
