package com.example.mini_deals

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

data class Condition(
    val partnerId: String,
    val feePercentage: Double,
    val version: Int
)

data class UpdateRequest(
    val baseVersion: Int,
    val feePercentage: Double
)

@RestController
@RequestMapping("/v1/partners")
class DealsController(
    private val dealsService: DealsService
) {
    // ROTA 1: Ler a condição comercial ativa de um parceiro
    @GetMapping("/{partnerId}/conditions")
    fun getCondition(@PathVariable("partnerId") partnerId: String): ResponseEntity<Any> {
        val condition = dealsService.getActiveCondition(partnerId)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(mapOf("error" to "Parceiro não encontrado"))

        return ResponseEntity.ok(condition)
    }

    // ROTA 2: Atualizar condição com Controlo de Concorrência Otimista + Audit Log + Evento
    @PutMapping("/{partnerId}/conditions")
    fun updateCondition(
        @PathVariable("partnerId") partnerId: String,
        @RequestHeader(value = "X-Employee-Email", defaultValue = "desconhecido") actor: String,
        @RequestBody req: UpdateRequest
    ): ResponseEntity<Any> {
        return try {
            dealsService.updateCondition(partnerId, actor, req)
            ResponseEntity.ok(mapOf("status" to "atualizado com sucesso"))
        } catch (e: ConditionConflictException) {
            ResponseEntity.status(HttpStatus.CONFLICT)
                .body(mapOf("error" to (e.message ?: "Conflito de versão")))
        }
    }

    // ROTA 3: Gerar link temporário para o contrato no S3
    @GetMapping("/{partnerId}/contract-url")
    fun getContractUrl(@PathVariable("partnerId") partnerId: String): Map<String, String> {
        val url = dealsService.getContractUrl(partnerId)
        return mapOf("downloadUrl" to url)
    }
}