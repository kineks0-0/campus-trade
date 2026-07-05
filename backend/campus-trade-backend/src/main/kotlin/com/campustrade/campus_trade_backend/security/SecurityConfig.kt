package com.campustrade.campus_trade_backend.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
class SecurityConfig(
	private val jwtAuthenticationFilter: JwtAuthenticationFilter,
	private val jwtAuthenticationEntryPoint: JwtAuthenticationEntryPoint,
	private val jwtAccessDeniedHandler: JwtAccessDeniedHandler,
) {
	@Bean
	fun passwordEncoder(): PasswordEncoder {
		return BCryptPasswordEncoder()
	}

	@Bean
	fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
		http
			.csrf { csrf -> csrf.disable() }
			.sessionManagement { session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
			.exceptionHandling { exception ->
				exception.authenticationEntryPoint(jwtAuthenticationEntryPoint)
				exception.accessDeniedHandler(jwtAccessDeniedHandler)
			}
			.authorizeHttpRequests { authorize ->
				authorize.requestMatchers(
					"/swagger-ui.html",
					"/swagger-ui/**",
					"/v3/api-docs",
					"/v3/api-docs/**",
					"/v3/api-docs.yaml",
				).permitAll()
				authorize.requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
				authorize.requestMatchers(HttpMethod.GET, "/api/categories", "/api/products/**").permitAll()
				authorize.requestMatchers(HttpMethod.GET, "/uploads/products/**").permitAll()
				authorize.requestMatchers(HttpMethod.POST, "/api/files/product-images").hasRole("USER")
				authorize.requestMatchers(HttpMethod.POST, "/api/products/*/messages").hasRole("USER")
				authorize.requestMatchers("/api/admin/**").hasRole("ADMIN")
				authorize.requestMatchers("/api/user/**").hasRole("USER")
				authorize.anyRequest().authenticated()
			}
			.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)

		return http.build()
	}
}
