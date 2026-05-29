package com.example.envelopeapp.domain.repository

import kotlinx.coroutines.flow.Flow

interface BalanceRepository {
    fun getBalance(): Flow<Double>
    suspend fun withdraw(amount: Double)
    suspend fun deposit(amount: Double)
}