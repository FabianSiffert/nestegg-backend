package io.siffert.nestegg.backend.user

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import java.time.Instant
import java.util.UUID

interface AppUserRepository : JpaRepository<AppUser, UUID> {

	fun findByFirebaseUid(firebaseUid: String): AppUser?

	@Modifying
	@Query(
		value = """
			insert into app_user (id, firebase_uid, created_at)
			values (:id, :firebaseUid, :createdAt)
			on conflict (firebase_uid) do nothing
		""",
		nativeQuery = true,
	)
	fun insertIfAbsent(id: UUID, firebaseUid: String, createdAt: Instant): Int
}
