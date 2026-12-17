package com.example.mini_bff

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientResponseException

@RestController
@RequestMapping("/api/partners")
class BffController {

    // Cliente HTTP do Spring para chamar o serviço interno (mini-deals)
    private val dealsClient = RestClient.create("http://localhost:8080")

    @GetMapping("/{partnerId}/conditions")
    fun getCondition(
        @PathVariable partnerId: String,
        @RequestHeader(value = "Authorization", required = false) token: String?
    ): ResponseEntity<String> {

        // 1. Simula a validação do token da Azure no BFF
        if (token != "Bearer token-valido-azure") {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("""{"error":"Token Azure inválido ou em falta"}""")
        }

        // 2. Reencaminha o pedido para o mini-deals já com a identidade do colaborador
        return try {
            val body = dealsClient.get()
                .uri("/v1/partners/{id}/conditions", partnerId)
                .header("X-Employee-Email", "maria.silva@wellhub.com")
                .retrieve()
                .body(String::class.java)

            ResponseEntity.ok()
                .header("Content-Type", "application/json")
                .body(body)
        } catch (e: RestClientResponseException) {
            ResponseEntity.status(e.statusCode)
                .header("Content-Type", "application/json")
                .body(e.responseBodyAsString)
        }
    }
}