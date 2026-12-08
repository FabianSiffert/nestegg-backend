package io.siffert.nestegg.backend.common

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource

@ConfigurationProperties(prefix = "nestegg.cors")
data class CorsProperties(
	val allowedOrigins: List<String> = emptyList(),
)

@Configuration
@EnableConfigurationProperties(CorsProperties::class)
class CorsConfig {

	@Bean
	fun corsConfigurationSource(corsProperties: CorsProperties): CorsConfigurationSource {
		val configuration = CorsConfiguration().apply {
			allowedOrigins = corsProperties.allowedOrigins
			allowedMethods = listOf("GET", "POST", "PUT", "DELETE")
			allowedHeaders = listOf("Authorization", "Content-Type")
			// Browsers hide non-safelisted response headers from JavaScript; the web client needs Location after POST.
			exposedHeaders = listOf("Location")
		}
		return UrlBasedCorsConfigurationSource().apply {
			registerCorsConfiguration("/api/**", configuration)
		}
	}
}
