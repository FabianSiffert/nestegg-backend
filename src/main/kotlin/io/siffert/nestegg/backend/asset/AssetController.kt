package io.siffert.nestegg.backend.asset

import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder
import java.util.UUID

// springdoc derives each operationId from the method name; renaming a method renames it in the generated client.
@RestController
@RequestMapping("/api/v1/assets")
@Tag(name = "Assets")
class AssetController(
	private val assetService: AssetService,
) {

	@GetMapping
	fun listAssets(): List<AssetResponse> = assetService.list()

	@GetMapping("/{assetId}")
	fun getAsset(@PathVariable assetId: UUID): AssetResponse = assetService.get(assetId)

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	fun createAsset(@Valid @RequestBody request: AssetRequest): ResponseEntity<AssetResponse> {
		val created = assetService.create(request)
		val location = ServletUriComponentsBuilder.fromCurrentRequest()
			.path("/{id}")
			.buildAndExpand(created.id)
			.toUri()
		return ResponseEntity.created(location).body(created)
	}

	@PutMapping("/{assetId}")
	fun updateAsset(
		@PathVariable assetId: UUID,
		@Valid @RequestBody request: AssetRequest,
	): AssetResponse = assetService.update(assetId, request)

	@DeleteMapping("/{assetId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	fun deleteAsset(@PathVariable assetId: UUID) {
		assetService.delete(assetId)
	}
}
