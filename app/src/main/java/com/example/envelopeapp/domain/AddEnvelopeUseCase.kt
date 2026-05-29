package com.example.envelopeapp.domain

import com.example.envelopeapp.di.ServiceLocator
import com.example.envelopeapp.domain.model.Envelope
import com.example.envelopeapp.domain.repository.BalanceRepository
import com.example.envelopeapp.domain.repository.EnvelopeRepository

class AddEnvelopeUseCase(
    private val balanceRepository: BalanceRepository = ServiceLocator.balanceRepository,
    private val envelopeRepository: EnvelopeRepository = ServiceLocator.envelopeRepository
) {

    suspend fun addEnvelope(
        envelope: Envelope
    ) {
        envelopeRepository.addEnvelope(envelope)
        balanceRepository.withdraw(envelope.amount)
    }

}