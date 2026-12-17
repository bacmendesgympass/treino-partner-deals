package com.example.mini_deals

import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

class ConditionConflictException(message: String) : RuntimeException(message)

@Service
class DealsService(
    private val jdbc: JdbcTemplate,
    private val s3Service: S3Service,
    private val eventPublisher: ApplicationEventPublisher
) {
    private val logger = LoggerFactory.getLogger(DealsService::class.java)

    fun getActiveCondition(partnerId: String): Condition? {
        return try {
            jdbc.queryForObject(
                """
                SELECT partner_id, fee_percentage, version
                FROM commercial_conditions
                WHERE partner_id = ? AND valid_to IS NULL
                """.trimIndent(),
                { rs, _ ->
                    Condition(
                        partnerId = rs.getString("partner_id"),
                        feePercentage = rs.getDouble("fee_percentage"),
                        version = rs.getInt("version")
                    )
                },
                partnerId
            )
        } catch (e: EmptyResultDataAccessException) {
            null
        }
    }

    @Transactional
    fun updateCondition(partnerId: String, actor: String, req: UpdateRequest) {
        val rowsAffected = jdbc.update(
            """
            UPDATE commercial_conditions
            SET fee_percentage = ?, version = version + 1
            WHERE partner_id = ? AND valid_to IS NULL AND version = ?
            """.trimIndent(),
            req.feePercentage, partnerId, req.baseVersion
        )

        if (rowsAffected == 0) {
            logger.warn(
                "Conflito de versão ao atualizar parceiro={} pelo ator={} (baseVersion={})",
                partnerId, actor, req.baseVersion
            )
            throw ConditionConflictException("Conflito: a condição já foi alterada por outra negociação")
        }

        val details = "Taxa alterada para ${req.feePercentage} (a partir da v${req.baseVersion})"
        jdbc.update(
            "INSERT INTO audit_log (actor, action, details) VALUES (?, ?, ?)",
            actor, "UPDATE_CONDITION", details
        )

        val newVersion = req.baseVersion + 1
        eventPublisher.publishEvent(
            PartnerConditionUpdatedEvent(
                partnerId = partnerId,
                feePercentage = req.feePercentage,
                version = newVersion,
                updatedBy = actor
            )
        )
    }

    fun getContractUrl(partnerId: String): String {
        return s3Service.gerarLinkTemporario(partnerId)
    }
}