package io.siffert.nestegg.backend.asset

import io.siffert.nestegg.backend.common.toApiString
import io.siffert.nestegg.backend.price.PricePoint
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

data class AssetRequest(
	@field:NotBlank
	@field:Size(max = 200)
	val name: String,

	val type: AssetType,

	@field:Pattern(regexp = "^[A-Z]{3}$")
	val currency: String,

	@field:Size(max = 2000)
	val notes: String? = null,
)

data class AssetResponse(
	val id: UUID,
	val name: String,
	val type: AssetType,
	val currency: String,
	@field:Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	val notes: String?,
	val createdAt: Instant,
	@field:Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	val latestPrice: LatestPriceResponse?,
)

data class LatestPriceResponse(
	val unitPrice: String,
	val recordedAt: Instant,
)

fun AssetRequest.toEntity(id: UUID = UUID.randomUUID(), createdAt: Instant = Instant.now()) = Asset(
	id = id,
	name = name,
	type = type,
	currency = currency,
	notes = notes,
	createdAt = createdAt,
)

fun Asset.toResponse(latestPrice: PricePoint?) = AssetResponse(
	id = id,
	name = name,
	type = type,
	currency = currency,
	notes = notes,
	createdAt = createdAt,
	latestPrice = latestPrice?.toLatestPriceResponse(),
)

fun PricePoint.toLatestPriceResponse() = LatestPriceResponse(
	unitPrice = unitPrice.toApiString(),
	recordedAt = recordedAt,
)
