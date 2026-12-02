package io.siffert.nestegg.backend.price

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.util.UUID

interface PricePointRepository : JpaRepository<PricePoint, UUID> {

	fun findByAssetIdOrderByRecordedAtAsc(assetId: UUID): List<PricePoint>

	fun findByIdAndAssetId(id: UUID, assetId: UUID): PricePoint?

	fun findFirstByAssetIdOrderByRecordedAtDescCreatedAtDesc(assetId: UUID): PricePoint?

	@Query(
		value = """
			select distinct on (asset_id) *
			from price_point
			order by asset_id, recorded_at desc, created_at desc
		""",
		nativeQuery = true,
	)
	fun findLatestPerAsset(): List<PricePoint>
}
