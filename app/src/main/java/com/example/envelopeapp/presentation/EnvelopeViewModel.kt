package com.example.envelopeapp.presentation


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.envelopeapp.domain.AddEnvelopeUseCase
import com.example.envelopeapp.domain.AddIncomeUseCase
import com.example.envelopeapp.domain.AddMoneyToEnvelopeUseCase
import com.example.envelopeapp.domain.GetBalanceUseCase
import com.example.envelopeapp.domain.GetEnvelopesUseCase
import com.example.envelopeapp.domain.SpendEnvelopeUseCase
import com.example.envelopeapp.domain.model.Envelope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EnvelopeViewModel(
    private val addEnvelopeUseCase: AddEnvelopeUseCase = AddEnvelopeUseCase(),
    private val addIncomeUseCase: AddIncomeUseCase = AddIncomeUseCase(),
    private val addMoneyToEnvelopeUseCase: AddMoneyToEnvelopeUseCase = AddMoneyToEnvelopeUseCase(),
    private val spendEnvelopeUseCase: SpendEnvelopeUseCase = SpendEnvelopeUseCase(),
    private val getEnvelopesUseCase: GetEnvelopesUseCase = GetEnvelopesUseCase(),
    private val getBalanceUseCase: GetBalanceUseCase = GetBalanceUseCase()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        UiState()
    )
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getEnvelopesUseCase.getEnvelopes().collect { envelopes ->
                _uiState.update {
                    it.copy(envelopes = envelopes)
                }
            }
        }
        viewModelScope.launch {
            getBalanceUseCase.getBalance().collect { amount ->
                _uiState.update {
                    it.copy(
                        balance = amount
                    )
                }
            }
        }
    }

    private val _showDialog = MutableStateFlow<DialogState>(DialogState.None)
    val showDialog = _showDialog.asStateFlow()

    fun onAddEnvelopeTap() {
        _showDialog.update {
            DialogState.AddEnvelope
        }
    }

    fun addEnvelope(envelopeName: String, envelopeAmount: Double) {
        viewModelScope.launch {
            addEnvelopeUseCase.addEnvelope(
                Envelope(
                    name = envelopeName,
                    amount = envelopeAmount
                )
            )
        }
        onDismissDialog()
    }

    fun onDismissDialog() {
        _showDialog.update {
            DialogState.None
        }
    }

    fun onAddIncomeTap() {
        _showDialog.update {
            DialogState.AddIncome
        }
    }

    fun addIncome(amount: Double) {
        viewModelScope.launch {
            addIncomeUseCase.addIncome(
                amount
            )
        }

        onDismissDialog()
    }

    fun onSpendTap(envelope: Envelope) {
        _showDialog.update {
            DialogState.Spend(envelope)
        }
    }

    fun dismissSpendDialog() {
        onDismissDialog()
    }

    fun onSpendEnvelope(envelope: Envelope, amount: Double) {
        viewModelScope.launch {
            spendEnvelopeUseCase.spendEnvelope(
                envelope, amount
            )
        }
        onDismissDialog()
    }

    fun validateEnvelopeSpendValue(envelope: Envelope, amount: Double): Boolean {
        return (_uiState.value.envelopes.find { envelope.id == it.id }?.amount
            ?: 0.0) >= amount
    }

    fun onAddEnvelopeMoneyTap(envelope: Envelope) {
        _showDialog.update {
            DialogState.AddMoney(envelope)
        }
    }

    fun onDismissAddEnvelopeMoney() {
        onDismissDialog()
    }

    fun validateAddMoneyToEnvelope(amount: Double): Boolean {
        return (amount <= _uiState.value.balance)
    }

    fun addMoneyToEnvelope(envelope: Envelope, amount: Double) {
        viewModelScope.launch {
            addMoneyToEnvelopeUseCase.addMoneyToEnvelope(
                envelope, amount
            )
        }
        onDismissDialog()
    }
}