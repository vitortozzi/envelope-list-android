package com.example.envelopeapp.data

import com.example.envelopeapp.domain.repository.BalanceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

class BalanceRepositoryImpl : BalanceRepository {

    private val balance = MutableStateFlow(0.0)

    override fun getBalance(): Flow<Double> {
        return balance.asStateFlow()
    }

    override suspend fun withdraw(amount: Double) {
        withContext(Dispatchers.IO) {
            balance.update {
                it - amount
            }
        }

    }

    override suspend fun deposit(amount: Double) {
        withContext(Dispatchers.IO) {
            balance.update {
                it + amount
            }
        }
    }
}