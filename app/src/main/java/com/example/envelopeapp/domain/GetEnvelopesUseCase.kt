package com.example.envelopeapp.domain

import com.example.envelopeapp.di.ServiceLocator
import com.example.envelopeapp.domain.model.Envelope
import com.example.envelopeapp.domain.repository.EnvelopeRepository
import kotlinx.coroutines.flow.Flow

class GetEnvelopesUseCase(
    private val repository: EnvelopeRepository = ServiceLocator.envelopeRepository
) {
    fun getEnvelopes() : Flow<List<Envelope>> = repository.getEnvelopes()
}