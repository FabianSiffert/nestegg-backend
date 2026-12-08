package io.siffert.nestegg.backend.user

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant
import java.util.UUID

@Service
@Transactional(readOnly = true)
class AppUserService(
	private val appUserRepository: AppUserRepository,
	private val clock: Clock,
) {

	@Transactional
	fun findOrCreate(firebaseUid: String): UUID {
		appUserRepository.findByFirebaseUid(firebaseUid)?.let { return it.id }
		appUserRepository.insertIfAbsent(UUID.randomUUID(), firebaseUid, Instant.now(clock))
		return appUserRepository.findByFirebaseUid(firebaseUid)?.id
			?: error("User $firebaseUid missing after insert")
	}
}
