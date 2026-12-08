package io.siffert.nestegg.backend.user

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "app_user")
class AppUser(
	@Id
	val id: UUID = UUID.randomUUID(),

	@Column(name = "firebase_uid", nullable = false, updatable = false, length = 128)
	val firebaseUid: String,

	@Column(nullable = false, updatable = false)
	val createdAt: Instant,
)
