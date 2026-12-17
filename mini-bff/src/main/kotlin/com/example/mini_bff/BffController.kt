package com.example.mini_bff

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/partners")
class BffController(
    private val dealsClient: DealsClient
) {

    @GetMapping("/{partnerId}/conditions")
    fun getCondition(
        @PathVariable partnerId: String,
        @RequestHeader(value = "Authorization", required = false) token: String?
    ): ResponseEntity<Any> {

        // 1. Simula a validação do token da Azure no BFF
        if (token != "Bearer token-valido-azure") {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(mapOf("error" to "Token Azure inválido ou em falta"))
        }

        // 2. Chama o mini-deals através do DealsClient (com timeouts e tratamento de erros)
        return try {
            val condition = dealsClient.getCondition(
                partnerId = partnerId,
                employeeEmail = "maria.silva@wellhub.com"
            )
            ResponseEntity.ok(condition)
        } catch (e: PartnerNotFoundException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(mapOf("error" to (e.message ?: "Parceiro não encontrado")))
        } catch (e: DealsServiceUnavailableException) {
            ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(mapOf("error" to (e.message ?: "Serviço de deals temporariamente indisponível")))
        }
    }
}