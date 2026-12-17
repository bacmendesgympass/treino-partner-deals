package com.example.mini_deals

import java.time.Instant

data class PartnerConditionUpdatedEvent(
    val partnerId: String,
    val feePercentage: Double,
    val version: Int,
    val updatedBy: String,
    val occurredAt: Instant = Instant.now()
)