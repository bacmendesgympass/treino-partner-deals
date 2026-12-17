package com.example.mini_deals

import org.slf4j.LoggerFactory
import org.springframework.context.event.EventListener
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component

@Component
class SalesforceSyncConsumer {

    private val logger = LoggerFactory.getLogger(SalesforceSyncConsumer::class.java)

    @Async
    @EventListener
    fun onPartnerConditionUpdated(event: PartnerConditionUpdatedEvent) {
        logger.info(
            "A sincronizar condição comercial com Salesforce: parceiro={}, fee={}%, versão={}, ator={}",
            event.partnerId,
            event.feePercentage,
            event.version,
            event.updatedBy
        )
        // Aqui, num sistema real, chamarias o cliente HTTP/gRPC do Salesforce ou publicarias no Kafka
    }
}