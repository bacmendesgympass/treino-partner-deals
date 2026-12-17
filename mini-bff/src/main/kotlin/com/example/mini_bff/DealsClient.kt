package com.example.mini_bff

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Component
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.RestClient
import java.time.Duration

data class PartnerConditionDto(
    val partnerId: String,
    val feePercentage: Double,
    val version: Int
)

class PartnerNotFoundException(message: String) : RuntimeException(message)
class DealsServiceUnavailableException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

@Component
class DealsClient(
    @Value("\${deals.service.url}") baseUrl: String
) {
    private val restClient: RestClient

    init {
        val factory = SimpleClientHttpRequestFactory().apply {
            setConnectTimeout(Duration.ofSeconds(2))
            setReadTimeout(Duration.ofSeconds(3))
        }
        this.restClient = RestClient.builder()
            .baseUrl(baseUrl)
            .requestFactory(factory)
            .build()
    }

    fun getCondition(partnerId: String, employeeEmail: String): PartnerConditionDto {
        return try {
            restClient.get()
                .uri("/v1/partners/{id}/conditions", partnerId)
                .header("X-Employee-Email", employeeEmail)
                .retrieve()
                .body(PartnerConditionDto::class.java)
                ?: throw DealsServiceUnavailableException("Resposta vazia do mini-deals")
        } catch (e: HttpClientErrorException) {
            if (e.statusCode == HttpStatus.NOT_FOUND) {
                throw PartnerNotFoundException("Parceiro $partnerId não encontrado")
            }
            throw DealsServiceUnavailableException("Erro HTTP ${e.statusCode} ao chamar mini-deals", e)
        } catch (e: Exception) {
            throw DealsServiceUnavailableException("Falha ou timeout ao comunicar com o mini-deals", e)
        }
    }
}