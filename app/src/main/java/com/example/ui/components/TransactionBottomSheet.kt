package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.formatSavingsAmount

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionBottomSheet(
    isDeposit: Boolean,
    currencySymbol: String,
    maxWithdrawAmount: Long,
    onDismiss: () -> Unit,
    onConfirm: (amount: Long, note: String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var amountError by remember { mutableStateOf(false) }

    val parsedAmount = amountText.toLongOrNull() ?: 0L
    val quickChips = if (isDeposit) {
        listOf(100L, 500L, 1000L, 2500L)
    } else {
        listOf(100L, 500L, 1000L).filter { it <= maxWithdrawAmount }
            .ifEmpty { listOf(maxWithdrawAmount).filter { it > 0L } }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(
                    if (isDeposit) R.string.add_money_action else R.string.withdraw_money_action,
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    amountText = input.filter { it.isDigit() }.take(10)
                    amountError = false
                },
                label = { Text(stringResource(R.string.transaction_amount_label)) },
                prefix = if (currencySymbol.isNotEmpty()) {
                    { Text(currencySymbol) }
                } else {
                    null
                },
                isError = amountError,
                supportingText = if (amountError) {
                    { Text(stringResource(R.string.error_amount_invalid)) }
                } else {
                    null
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_amount_input"),
            )

            if (quickChips.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    quickChips.forEach { preset ->
                        Surface(
                            onClick = {
                                amountText = preset.toString()
                                amountError = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = formatSavingsAmount(preset, currencySymbol),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it.take(60) },
                label = { Text(stringResource(R.string.transaction_note_label)) },
                placeholder = { Text(stringResource(R.string.transaction_note_placeholder)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transaction_note_input"),
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val value = amountText.toLongOrNull() ?: 0L
                    if (value <= 0L) {
                        amountError = true
                    } else {
                        onConfirm(value, noteText.trim())
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("confirm_transaction_button"),
            ) {
                val buttonLabel = if (parsedAmount > 0L) {
                    val formatted = formatSavingsAmount(parsedAmount, currencySymbol)
                    stringResource(
                        if (isDeposit) R.string.confirm_deposit_action else R.string.confirm_withdraw_action,
                        formatted,
                    )
                } else {
                    stringResource(
                        if (isDeposit) R.string.add_money_action else R.string.withdraw_money_action,
                    )
                }
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
