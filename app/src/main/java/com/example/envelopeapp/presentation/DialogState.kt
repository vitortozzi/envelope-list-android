package com.example.envelopeapp.presentation

import com.example.envelopeapp.domain.model.Envelope

sealed class DialogState {
    object None: DialogState()
    object AddIncome: DialogState()
    object AddEnvelope: DialogState()
    data class Spend(val envelope: Envelope): DialogState()
    data class AddMoney(val envelope: Envelope) : DialogState()
}
