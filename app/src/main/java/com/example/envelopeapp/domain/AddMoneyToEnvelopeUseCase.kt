package com.example.envelopeapp.domain

import com.example.envelopeapp.di.ServiceLocator
import com.example.envelopeapp.domain.model.Envelope
import com.example.envelopeapp.domain.repository.BalanceRepository
import com.example.envelopeapp.domain.repository.EnvelopeRepository

class AddMoneyToEnvelopeUseCase(
    private val balanceRepository: BalanceRepository = ServiceLocator.balanceRepository,
    private val envelopeRepository: EnvelopeRepository = ServiceLocator.envelopeRepository
) {
    suspend fun addMoneyToEnvelope(
        envelope: Envelope,
        amount: Double
    ) {
        balanceRepository.withdraw(amount)
        envelopeRepository.updateEnvelope(
            envelope.copy(amount = envelope.amount + amount)
        )
    }
}