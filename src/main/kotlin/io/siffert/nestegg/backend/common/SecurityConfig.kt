package io.siffert.nestegg.backend.common

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.invoke
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.SecurityFilterChain
import org.springframework.web.servlet.HandlerExceptionResolver

@Configuration
class SecurityConfig {

	@Bean
	fun securityFilterChain(
		http: HttpSecurity,
		@Qualifier("handlerExceptionResolver") handlerExceptionResolver: HandlerExceptionResolver,
	): SecurityFilterChain {
		val bearerTokenEntryPoint = BearerTokenAuthenticationEntryPoint()
		// Authentication fails in the filter chain before MVC; forwarding to the HandlerExceptionResolver lets GlobalExceptionHandler render the 401 as ProblemDetail.
		val problemDetailEntryPoint = AuthenticationEntryPoint { request, response, exception ->
			bearerTokenEntryPoint.commence(request, response, exception)
			handlerExceptionResolver.resolveException(request, response, null, exception)
		}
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
			exceptionHandling {
				authenticationEntryPoint = problemDetailEntryPoint
			}
			oauth2ResourceServer {
				authenticationEntryPoint = problemDetailEntryPoint
				jwt { }
			}
		}
		return http.build()
	}
}
