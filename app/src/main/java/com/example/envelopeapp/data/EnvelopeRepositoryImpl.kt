package com.example.envelopeapp.data

import com.example.envelopeapp.domain.model.Envelope
import com.example.envelopeapp.domain.repository.EnvelopeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

class EnvelopeRepositoryImpl : EnvelopeRepository {

    private val envelopes = MutableStateFlow<List<Envelope>>(
        emptyList()
    )

    override fun getEnvelopes(): Flow<List<Envelope>> {
        return envelopes.asStateFlow()
    }

    override suspend fun addEnvelope(envelope: Envelope) {
        withContext(Dispatchers.IO) {
            envelopes.update {
                it + envelope
            }
        }
    }

    override suspend fun updateEnvelope(envelope: Envelope) {
        withContext(Dispatchers.IO) {
            envelopes.update { currentEnvelopes ->
                currentEnvelopes.map {
                    if (it.id == envelope.id) {
                        envelope
                    } else it
                }
            }
        }
    }

    override suspend fun deleteEnvelope(id: String) {
        withContext(Dispatchers.IO) {
            envelopes.update { currentEnvelopes ->
                currentEnvelopes.filter { it.id != id }
            }
        }
    }
}