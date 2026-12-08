package io.siffert.nestegg.backend.user

import io.siffert.nestegg.backend.TestcontainersConfiguration
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@SpringBootTest
@Import(TestcontainersConfiguration::class)
class AppUserServiceTest @Autowired constructor(
	private val appUserService: AppUserService,
	private val appUserRepository: AppUserRepository,
) {

	@BeforeEach
	fun cleanDatabase() {
		appUserRepository.deleteAll()
	}

	@Test
	fun `creates a user on first sight and returns the same id afterwards`() {
		val firstId = appUserService.findOrCreate("firebase-uid-a")
		val secondId = appUserService.findOrCreate("firebase-uid-a")

		assertEquals(firstId, secondId)
		assertEquals(1L, appUserRepository.count())
	}

	@Test
	fun `creates separate users for different firebase uids`() {
		val idA = appUserService.findOrCreate("firebase-uid-a")
		val idB = appUserService.findOrCreate("firebase-uid-b")

		assertNotEquals(idA, idB)
		assertEquals(2L, appUserRepository.count())
	}
}
