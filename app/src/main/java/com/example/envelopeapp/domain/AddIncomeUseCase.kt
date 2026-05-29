package com.example.envelopeapp.domain

import com.example.envelopeapp.di.ServiceLocator
import com.example.envelopeapp.domain.repository.BalanceRepository

class AddIncomeUseCase(
    private val balanceRepository: BalanceRepository = ServiceLocator.balanceRepository
) {

    suspend fun addIncome(amount: Double) {
        balanceRepository.deposit(amount)
    }

}