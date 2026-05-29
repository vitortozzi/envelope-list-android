package com.example.envelopeapp.domain.model

import java.util.UUID

data class Envelope(
    val id: String = UUID.randomUUID().toString(),
    val amount: Double,
    val name: String,
)