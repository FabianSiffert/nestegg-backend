package io.siffert.nestegg.backend.common

import io.siffert.nestegg.backend.TestcontainersConfiguration
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import kotlin.io.path.Path
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText
import kotlin.test.fail

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class)
class OpenApiSpecTest @Autowired constructor(
	private val mockMvc: MockMvc,
) {

	@Test
	fun `openapi json matches the generated specification`() {
		val generated = mockMvc.get("/v3/api-docs")
			.andExpect { status { isOk() } }
			.andReturn()
			.response
			.getContentAsString(Charsets.UTF_8) + "\n"
		val committed = specFile.takeIf { it.exists() }?.readText()

		if (generated != committed) {
			specFile.writeText(generated)
			fail("openapi.json was outdated and has been regenerated. Review and commit it.")
		}
	}

	private companion object {
		val specFile = Path("openapi.json")
	}
}
