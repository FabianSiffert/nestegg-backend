package io.siffert.nestegg.backend.common

import io.siffert.nestegg.backend.TestcontainersConfiguration
import org.hamcrest.Matchers.containsString
import org.hamcrest.Matchers.containsStringIgnoringCase
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.options

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class)
class SecurityConfigTest @Autowired constructor(
	private val mockMvc: MockMvc,
) {

	@Test
	fun `rejects a request without a token as problem detail`() {
		mockMvc.get("/api/v1/assets").andExpect {
			status { isUnauthorized() }
			header { string("WWW-Authenticate", containsString("Bearer")) }
			content { contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON) }
			jsonPath("$.status") { value(401) }
			jsonPath("$.detail") { value("Missing or invalid bearer token") }
			jsonPath("$.requestId") { exists() }
		}
	}

	@Test
	fun `rejects a malformed token as problem detail`() {
		mockMvc.get("/api/v1/assets") {
			header("Authorization", "Bearer not-a-jwt")
		}.andExpect {
			status { isUnauthorized() }
			header { string("WWW-Authenticate", containsString("invalid_token")) }
			content { contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON) }
			jsonPath("$.status") { value(401) }
			jsonPath("$.requestId") { exists() }
		}
	}

	@Test
	fun `allows a cors preflight with an authorization header from the web client`() {
		mockMvc.options("/api/v1/assets") {
			header("Origin", "http://localhost:5173")
			header("Access-Control-Request-Method", "GET")
			header("Access-Control-Request-Headers", "authorization")
		}.andExpect {
			status { isOk() }
			header { string("Access-Control-Allow-Origin", "http://localhost:5173") }
			header { string("Access-Control-Allow-Headers", containsStringIgnoringCase("Authorization")) }
		}
	}
}
