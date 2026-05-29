package com.example.envelopeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.envelopeapp.domain.model.Envelope
import com.example.envelopeapp.presentation.DialogState
import com.example.envelopeapp.presentation.EnvelopeViewModel
import com.example.envelopeapp.ui.theme.EnvelopeAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel: EnvelopeViewModel by viewModels()
        setContent {
            EnvelopeAppTheme {
                val uiState = viewModel.uiState.collectAsStateWithLifecycle()
                val showDialog by viewModel.showDialog.collectAsStateWithLifecycle()
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    floatingActionButton = {
                        ExpandableFabMenu(
                            onAddEnvelope = { viewModel.onAddEnvelopeTap() },
                            onAddIncome = { viewModel.onAddIncomeTap() }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                innerPadding
                            )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Balance(
                                balance = uiState.value.balance,
                            )
                            Envelopes(
                                envelopes = uiState.value.envelopes,
                                onSpendTap = {
                                    viewModel.onSpendTap(it)
                                },
                                onAddMoneyTap = {
                                    viewModel.onAddEnvelopeMoneyTap(it)
                                },
                                modifier = Modifier
                                    .fillMaxSize()
                            )
                        }
                        when (val stateDialog = showDialog) {
                            DialogState.AddEnvelope -> {
                                EnvelopeDialog(
                                    addEnvelope = { name, amount ->
                                        viewModel.addEnvelope(
                                            name,
                                            amount
                                        )
                                    },
                                    onDismiss = viewModel::onDismissDialog
                                )
                            }

                            DialogState.AddIncome -> {
                                IncomeDialog(
                                    addIncome = {
                                        viewModel.addIncome(it)
                                    }, onDismiss = {
                                        viewModel.onDismissDialog()
                                    }
                                )
                            }

                            is DialogState.AddMoney -> {
                                AddMoneyToIncomeDialog(
                                    envelope = stateDialog.envelope,
                                    onAddMoneyToIncome = { envelope, amount ->
                                        viewModel.addMoneyToEnvelope(envelope, amount)
                                    },
                                    onDismiss = {
                                        viewModel.onDismissAddEnvelopeMoney()
                                    },
                                    validate = { amount ->
                                        viewModel.validateAddMoneyToEnvelope(amount)
                                    }

                                )
                            }

                            DialogState.None -> {

                            }

                            is DialogState.Spend -> {
                                SpendDialog(
                                    envelope = stateDialog.envelope,
                                    validateEnvelopeSpendValue = { envelope, amount ->
                                        viewModel.validateEnvelopeSpendValue(
                                            envelope, amount
                                        )
                                    },
                                    onDismiss = {
                                        viewModel.dismissSpendDialog()
                                    },
                                    onSpend = { envelope, amount ->
                                        viewModel.onSpendEnvelope(
                                            envelope = envelope,
                                            amount = amount
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddMoneyToIncomeDialog(
    envelope: Envelope,
    onAddMoneyToIncome: (envelope: Envelope, amount: Double) -> Unit,
    validate: (amount: Double) -> Boolean,
    onDismiss: () -> Unit,
) {
    var amount by remember { mutableStateOf("") }
    var previewValue by remember { mutableStateOf(envelope.amount) }
    AlertDialog(
        onDismissRequest = {
            onDismiss()
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismiss()
                },
            ) {
                Text("Cancel")
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onAddMoneyToIncome(envelope, amount.toDoubleOrNull() ?: 0.0)
                },
                enabled = (validate(
                    amount.toDoubleOrNull() ?: 0.0
                ))
            ) {
                Text("Add Money")
            }
        },
        title = {
            Text("How much do you wanna add?")
        },
        text = {
            Column {
                Text("Envelope value preview: $$previewValue")
                OutlinedTextField(
                    value = amount,
                    onValueChange = {
                        previewValue = envelope.amount + (it.toDoubleOrNull() ?: 0.0)
                        amount = it
                    },
                    label = { Text("Amount ($)") },
                    isError = !validate(
                        amount.toDoubleOrNull() ?: 0.0
                    ),
                    supportingText = {
                        if (!validate(
                                amount.toDoubleOrNull() ?: 0.0
                            )
                        ) {
                            Text("Value higher then the balance available")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        }
    )
}

@Composable
fun SpendDialog(
    envelope: Envelope,
    validateEnvelopeSpendValue: (envelope: Envelope, amount: Double) -> Boolean,
    onSpend: (envelope: Envelope, amount: Double) -> Unit,
    onDismiss: () -> Unit
) {
    var amount by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = {
            onDismiss()
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismiss()
                },
            ) {
                Text("Cancel")
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSpend(envelope, amount.toDoubleOrNull() ?: 0.0)
                },
                enabled = (validateEnvelopeSpendValue(
                    envelope,
                    amount.toDoubleOrNull() ?: 0.0
                ))
            ) {
                Text("Add Spend")
            }
        },
        title = {
            Text("How much do you wanna spend?")
        },
        text = {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount ($)") },
                isError = !validateEnvelopeSpendValue(
                    envelope, amount.toDoubleOrNull() ?: 0.0
                ),
                supportingText = {
                    if (!validateEnvelopeSpendValue(
                            envelope, amount.toDoubleOrNull() ?: 0.0
                        )
                    ) {
                        Text("Value higher then the envelope")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )
        }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpandableFabMenu(
    onAddEnvelope: () -> Unit,
    onAddIncome: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    FloatingActionButtonMenu(
        expanded = isExpanded,
        button = {
            ToggleFloatingActionButton(
                checked = isExpanded,
                onCheckedChange = { isExpanded = it }
            ) {
                Icon(
                    if (isExpanded) Icons.Default.Close else Icons.Default.Add,
                    contentDescription = "Expand menu"
                )
            }
        },
        modifier = modifier
    ) {
        FloatingActionButtonMenuItem(
            onClick = {
                onAddEnvelope()
            },
            text = { Text("Add Envelope") },
            icon = { Icon(Icons.Default.Add, contentDescription = null) }
        )
        FloatingActionButtonMenuItem(
            onClick = {
                onAddIncome()
            },
            text = { Text("Add Income") },
            icon = { Icon(Icons.Default.Add, contentDescription = null) }
        )

    }
}

@Composable
fun EnvelopeDialog(
    modifier: Modifier = Modifier,
    addEnvelope: (String, Double) -> Unit,
    onDismiss: () -> Unit,
) {
    var envelopeName by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    AlertDialog(
        modifier = modifier,
        onDismissRequest = {
            onDismiss()
        },
        confirmButton = {
            TextButton(
                onClick = {
                    addEnvelope(envelopeName, amount.toDoubleOrNull() ?: 0.0)
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismiss()
                }
            ) {
                Text("Cancel")
            }
        },
        title = { Text("New Envelope") },
        text = {
            Column {
                OutlinedTextField(
                    value = envelopeName,
                    onValueChange = { envelopeName = it },
                    label = { Text("Envelope Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount ($)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        }
    )
}

@Composable
fun IncomeDialog(
    modifier: Modifier = Modifier,
    addIncome: (Double) -> Unit,
    onDismiss: () -> Unit,
) {
    var amount by remember { mutableStateOf("") }
    AlertDialog(
        modifier = modifier,
        onDismissRequest = {
            onDismiss()
        },
        confirmButton = {
            TextButton(
                onClick = {
                    addIncome(amount.toDoubleOrNull() ?: 0.0)
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismiss()
                }
            ) {
                Text("Cancel")
            }
        },
        title = { Text("New Income") },
        text = {
            Column {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount ($)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        }
    )
}


@Composable
fun Balance(
    balance: Double,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            "Balance: $$balance",
            style = MaterialTheme.typography.headlineMedium
        )
    }
}

@Composable
fun Envelopes(
    envelopes: List<Envelope>,
    onSpendTap: (Envelope) -> Unit,
    onAddMoneyTap: (Envelope) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(envelopes, key = { it.id }) {
                EnvelopeItem(
                    it,
                    onSpendTap = onSpendTap,
                    onAddMoneyTap = onAddMoneyTap
                )
            }
        }
    }

}

@Composable
fun EnvelopeItem(
    envelope: Envelope,
    onSpendTap: (Envelope) -> Unit,
    onAddMoneyTap: (Envelope) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.weight(1.0f)
        ) {
            Text(
                text = "Name: ${envelope.name}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text("Amount: $${envelope.amount}")
        }
        Button(
            modifier = Modifier.padding(end = 8.dp),
            onClick = {
                onSpendTap(envelope)
            }
        ) {
            Text("Spend")
        }
        Button(
            onClick = {
                onAddMoneyTap(envelope)
            }
        ) {
            Text("Add $")
        }

    }
}
