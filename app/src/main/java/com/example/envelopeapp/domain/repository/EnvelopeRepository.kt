package com.example.envelopeapp.domain.repository

import com.example.envelopeapp.domain.model.Envelope
import kotlinx.coroutines.flow.Flow

interface EnvelopeRepository {
    fun getEnvelopes(): Flow<List<Envelope>>
    suspend fun addEnvelope(envelope: Envelope)
    suspend fun updateEnvelope(envelope: Envelope)
    suspend fun deleteEnvelope(id: String)
}