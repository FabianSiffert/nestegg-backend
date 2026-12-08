package io.siffert.nestegg.backend.common

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain

@Configuration
class SecurityConfig {

	@Bean
	fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
		http {
			cors { }
			csrf { disable() }
			sessionManagement {
				sessionCreationPolicy = SessionCreationPolicy.STATELESS
			}
			authorizeHttpRequests {
				authorize("/api/**", authenticated)
				authorize("/v3/api-docs/**", permitAll)
				authorize("/swagger-ui.html", permitAll)
				authorize("/swagger-ui/**", permitAll)
				authorize("/actuator/health/**", permitAll)
				authorize("/error", permitAll)
				authorize(anyRequest, denyAll)
			}
			oauth2ResourceServer {
				jwt { }
			}
		}
		return http.build()
	}
}
