package io.siffert.nestegg.backend.asset

import io.siffert.nestegg.backend.common.NotFoundException
import io.siffert.nestegg.backend.price.PricePoint
import io.siffert.nestegg.backend.price.PricePointRepository
import org.springframework.data.domain.Sort
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class AssetService(
	private val assetRepository: AssetRepository,
	private val pricePointRepository: PricePointRepository,
) {

	fun list(): List<AssetResponse> {
		val latestPrices = pricePointRepository.findLatestPerAsset().associateBy { it.assetId }
		return assetRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
			.map { it.toResponse(latestPrices[it.id]) }
	}

	fun get(id: UUID): AssetResponse = findAsset(id).toResponse(findLatestPrice(id))

	fun requireExists(id: UUID) {
		if (!assetRepository.existsById(id)) {
			throw AssetNotFoundException(id)
		}
	}

	@Transactional
	fun create(request: AssetRequest): AssetResponse =
		assetRepository.save(request.toEntity()).toResponse(latestPrice = null)

	@Transactional
	fun update(id: UUID, request: AssetRequest): AssetResponse {
		val existing = findAsset(id)
		val replacement = request.toEntity(id = existing.id, createdAt = existing.createdAt)
		return assetRepository.save(replacement).toResponse(findLatestPrice(id))
	}

	@Transactional
	fun delete(id: UUID) {
		val asset = findAsset(id)
		assetRepository.delete(asset)
	}

	private fun findAsset(id: UUID): Asset =
		assetRepository.findByIdOrNull(id) ?: throw AssetNotFoundException(id)

	private fun findLatestPrice(assetId: UUID): PricePoint? =
		pricePointRepository.findFirstByAssetIdOrderByRecordedAtDescCreatedAtDesc(assetId)
}

class AssetNotFoundException(id: UUID) : NotFoundException("Asset $id not found")
