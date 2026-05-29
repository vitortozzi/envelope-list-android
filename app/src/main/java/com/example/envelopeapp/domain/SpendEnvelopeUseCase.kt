package com.example.envelopeapp.domain

import com.example.envelopeapp.di.ServiceLocator
import com.example.envelopeapp.domain.model.Envelope
import com.example.envelopeapp.domain.repository.EnvelopeRepository

class SpendEnvelopeUseCase(
    private val envelopeRepository: EnvelopeRepository = ServiceLocator.envelopeRepository
) {
    suspend fun spendEnvelope(
        envelope: Envelope,
        amount: Double
    ) {
        envelopeRepository.updateEnvelope(
            envelope.copy(amount = envelope.amount - amount)
        )
    }
}