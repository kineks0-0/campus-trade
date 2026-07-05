package com.campustrade.campus_trade_backend.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "campus-trade.debug")
class DebugProperties {
	var enabled: Boolean = false
	var admin: Admin = Admin()

	class Admin {
		var username: String = "admin"
		var password: String = "CampusTrade@2026"
		var nickname: String = "系统管理员"
	}
}
