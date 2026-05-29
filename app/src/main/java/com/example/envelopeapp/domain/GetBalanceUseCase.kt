package com.example.envelopeapp.domain

import com.example.envelopeapp.di.ServiceLocator
import com.example.envelopeapp.domain.repository.BalanceRepository
import kotlinx.coroutines.flow.Flow

class GetBalanceUseCase(
    private val balanceRepository: BalanceRepository = ServiceLocator.balanceRepository
) {

    fun getBalance() : Flow<Double> {
        return balanceRepository.getBalance()
    }
}