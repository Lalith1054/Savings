package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SavingsGoalEntity
import com.example.ui.GoalTemplate
import com.example.ui.theme.GoalIcon
import com.example.ui.theme.GoalPalette
import com.example.ui.theme.LocalSavingsDarkTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalFormBottomSheet(
    editingGoal: SavingsGoalEntity?,
    template: GoalTemplate?,
    usedColorKeys: Set<String>,
    suggestedColorKey: String,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSubmit: (title: String, target: Long, initialSaved: Long, iconKey: String, colorKey: String) -> Unit,
) {
    val isDark = LocalSavingsDarkTheme.current
    val isEditing = editingGoal != null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hasUnusedColors = usedColorKeys.size < GoalPalette.entries.size

    var title by remember(editingGoal, template) {
        mutableStateOf(editingGoal?.title ?: template?.title.orEmpty())
    }
    var targetText by remember(editingGoal, template) {
        mutableStateOf(
            when {
                editingGoal != null -> editingGoal.targetAmount.toString()
                template != null -> template.targetAmount.toString()
                else -> ""
            },
        )
    }
    var initialSavedText by remember(editingGoal, template) {
        mutableStateOf(
            if (template != null && template.initialSaved > 0L) {
                template.initialSaved.toString()
            } else {
                ""
            },
        )
    }
    var selectedIconKey by remember(editingGoal, template) {
        mutableStateOf(
            editingGoal?.iconKey ?: template?.iconKey ?: GoalIcon.TRAVEL_EXPLORE.key,
        )
    }
    var selectedColorKey by remember(editingGoal, template, suggestedColorKey, usedColorKeys) {
        val preferred = editingGoal?.colorKey ?: template?.colorKey ?: suggestedColorKey
        val initialColor = if (preferred in usedColorKeys && hasUnusedColors) {
            suggestedColorKey
        } else {
            preferred
        }
        mutableStateOf(initialColor)
    }

    var titleError by remember { mutableStateOf(false) }
    var targetError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(
                    if (isEditing) R.string.edit_goal_sheet_title else R.string.new_goal_sheet_title,
                ),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it.take(40)
                    titleError = false
                },
                label = { Text(stringResource(R.string.goal_name_label)) },
                placeholder = { Text(stringResource(R.string.goal_name_placeholder)) },
                isError = titleError,
                supportingText = if (titleError) {
                    { Text(stringResource(R.string.error_goal_name_empty)) }
                } else {
                    null
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_name_input"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { input ->
                        targetText = input.filter { it.isDigit() }.take(10)
                        targetError = false
                    },
                    label = { Text(stringResource(R.string.target_amount_label)) },
                    prefix = if (currencySymbol.isNotEmpty()) {
                        { Text(currencySymbol) }
                    } else {
                        null
                    },
                    isError = targetError,
                    supportingText = if (targetError) {
                        { Text(stringResource(R.string.error_target_invalid)) }
                    } else {
                        null
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = if (isEditing) ImeAction.Done else ImeAction.Next,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("goal_target_input"),
                )

                if (!isEditing) {
                    OutlinedTextField(
                        value = initialSavedText,
                        onValueChange = { input ->
                            initialSavedText = input.filter { it.isDigit() }.take(10)
                        },
                        label = { Text(stringResource(R.string.initial_saved_label)) },
                        prefix = if (currencySymbol.isNotEmpty()) {
                            { Text(currencySymbol) }
                        } else {
                            null
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("goal_initial_saved_input"),
                    )
                }
            }

            // Pastel Color Picker (unused colors prioritized; already-used colors disabled while unused remain)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.choose_color_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                val orderedPalettes = remember(usedColorKeys, selectedColorKey) {
                    GoalPalette.entries.sortedBy { palette ->
                        when {
                            palette.key == selectedColorKey -> 0
                            palette.key !in usedColorKeys -> 1
                            else -> 2
                        }
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    items(orderedPalettes) { palette ->
                        val isSelected = palette.key == selectedColorKey
                        val isTaken = palette.key in usedColorKeys && hasUnusedColors
                        val swatchColor = palette.containerColor(isDark)
                        val checkColor = palette.contentColor(isDark)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isTaken) swatchColor.copy(alpha = 0.35f) else swatchColor,
                                )
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            width = 2.5.dp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            shape = CircleShape,
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable(
                                    enabled = !isTaken,
                                    role = Role.RadioButton,
                                ) {
                                    selectedColorKey = palette.key
                                }
                                .testTag("color_swatch_${palette.key}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = palette.label,
                                    tint = checkColor,
                                    modifier = Modifier.size(22.dp),
                                )
                            } else if (isTaken) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(checkColor.copy(alpha = 0.35f)),
                                )
                            }
                        }
                    }
                }
            }

            // Material Symbols Rounded Filled Icon Picker
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.choose_icon_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                val selectedPalette = GoalPalette.fromKey(selectedColorKey)

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    items(GoalIcon.entries) { iconItem ->
                        val isSelected = iconItem.key == selectedIconKey
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isSelected) {
                                        selectedPalette.containerColor(isDark)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                )
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            width = 2.dp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            shape = RoundedCornerShape(16.dp),
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable(role = Role.RadioButton) {
                                    selectedIconKey = iconItem.key
                                }
                                .testTag("icon_option_${iconItem.key}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = iconItem.icon,
                                contentDescription = iconItem.label,
                                tint = if (isSelected) {
                                    selectedPalette.contentColor(isDark)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val cleanTitle = title.trim()
                    val parsedTarget = targetText.toLongOrNull() ?: 0L
                    val parsedInitial = initialSavedText.toLongOrNull() ?: 0L
                    titleError = cleanTitle.isEmpty()
                    targetError = parsedTarget <= 0L
                    if (!titleError && !targetError) {
                        onSubmit(
                            cleanTitle,
                            parsedTarget,
                            parsedInitial.coerceAtLeast(0L),
                            selectedIconKey,
                            selectedColorKey,
                        )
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
                    .testTag("submit_goal_button"),
            ) {
                Text(
                    text = stringResource(
                        if (isEditing) R.string.save_goal_action else R.string.create_goal_action,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
