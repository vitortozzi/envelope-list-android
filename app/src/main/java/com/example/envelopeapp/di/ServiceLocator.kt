package com.example.envelopeapp.di

import com.example.envelopeapp.data.BalanceRepositoryImpl
import com.example.envelopeapp.data.EnvelopeRepositoryImpl
import com.example.envelopeapp.domain.repository.BalanceRepository
import com.example.envelopeapp.domain.repository.EnvelopeRepository

object ServiceLocator {
    val envelopeRepository: EnvelopeRepository = EnvelopeRepositoryImpl()
    val balanceRepository: BalanceRepository = BalanceRepositoryImpl()
}