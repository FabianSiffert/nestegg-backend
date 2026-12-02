package io.siffert.nestegg.backend.common

import io.swagger.v3.oas.models.media.Content
import io.swagger.v3.oas.models.media.MediaType
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.oas.models.responses.ApiResponse
import org.springdoc.core.customizers.OpenApiCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig {

	@Bean
	fun problemResponsesCustomizer(): OpenApiCustomizer = OpenApiCustomizer { openApi ->
		openApi.components
			.addSchemas(INPUT_ERROR, inputErrorSchema())
			.addSchemas(PROBLEM_DETAIL, problemDetailSchema())

		openApi.paths?.values.orEmpty().flatMap { it.readOperations() }.forEach { operation ->
			val hasPathParameters = operation.parameters.orEmpty().any { it.`in` == "path" }
			if (operation.requestBody != null || hasPathParameters) {
				operation.responses.addApiResponse("400", problemResponse("Invalid input"))
			}
			if (hasPathParameters) {
				operation.responses.addApiResponse("404", problemResponse("Resource not found"))
			}
		}
	}

	private fun inputErrorSchema(): Schema<*> = objectSchema()
		.addProperty("field", typedSchema("string", "null"))
		.addProperty("code", typedSchema("string"))
		.addProperty("message", typedSchema("string"))
		.required(listOf("field", "code", "message"))

	private fun problemDetailSchema(): Schema<*> = objectSchema()
		.addProperty("status", typedSchema("integer"))
		.addProperty("title", typedSchema("string"))
		.addProperty("detail", typedSchema("string"))
		.addProperty("requestId", typedSchema("string"))
		.addProperty("errors", typedSchema("array").items(refSchema(INPUT_ERROR)))
		.required(listOf("status", "title", "detail", "requestId"))

	private fun problemResponse(description: String): ApiResponse = ApiResponse()
		.description(description)
		.content(Content().addMediaType(PROBLEM_JSON, MediaType().schema(refSchema(PROBLEM_DETAIL))))

	private fun objectSchema(): Schema<*> = typedSchema("object")

	private fun typedSchema(vararg types: String): Schema<*> = Schema<Any>().types(types.toSet())

	private fun refSchema(name: String): Schema<*> = Schema<Any>().`$ref`("#/components/schemas/$name")

	private companion object {
		const val INPUT_ERROR = "InputError"
		const val PROBLEM_DETAIL = "ProblemDetail"
		const val PROBLEM_JSON = "application/problem+json"
	}
}
