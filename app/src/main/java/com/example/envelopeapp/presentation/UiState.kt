package com.example.envelopeapp.presentation

import com.example.envelopeapp.domain.model.Envelope

data class UiState(
    val balance: Double = 0.0,
    val envelopes: List<Envelope> = emptyList()
)
