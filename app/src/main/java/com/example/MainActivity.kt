package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SavingsRepository
import com.example.data.local.PreferencesRepository
import com.example.data.local.SavingsDatabase
import com.example.data.local.SavingsGoalEntity
import com.example.ui.GoalTemplate
import com.example.ui.SavingsViewModel
import com.example.ui.components.CurrencyPickerDialog
import com.example.ui.components.GoalFormBottomSheet
import com.example.ui.components.TransactionBottomSheet
import com.example.ui.screens.GoalDetailScreen
import com.example.ui.screens.SavingsHomeScreen
import com.example.ui.theme.GoalPalette
import com.example.ui.theme.SavingsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        setContent {
            SavingsApp(
                onSystemBarThemeChanged = { isDark ->
                    val barStyle = if (isDark) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                    enableEdgeToEdge(
                        statusBarStyle = barStyle,
                        navigationBarStyle = barStyle,
                    )
                },
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SavingsApp(
    onSystemBarThemeChanged: (Boolean) -> Unit = {},
) {
    val context = LocalContext.current
    val repository = remember(context) {
        val db = SavingsDatabase.getInstance(context)
        val prefs = PreferencesRepository(context)
        SavingsRepository(db.savingsDao(), prefs)
    }
    val viewModel: SavingsViewModel = viewModel(
        factory = SavingsViewModel.Factory(repository),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isDarkTheme) {
        onSystemBarThemeChanged(uiState.isDarkTheme)
    }

    var showGoalForm by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }
    var pendingTemplate by remember { mutableStateOf<GoalTemplate?>(null) }
    var transactionSheetMode by remember { mutableStateOf<Boolean?>(null) } // true = deposit, false = withdraw
    var showCurrencyDialog by remember { mutableStateOf(false) }

    val initialDepositNote = stringResource(R.string.initial_deposit_note)
    val defaultDepositNote = stringResource(R.string.default_deposit_note)

    SavingsTheme(darkTheme = uiState.isDarkTheme) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            val isExpanded = maxWidth >= 680.dp

            if (isExpanded) {
                // Adaptive two-pane list-detail layout for tablets and unfolded screens
                Row(modifier = Modifier.fillMaxSize()) {
                    SavingsHomeScreen(
                        uiState = uiState,
                        onGoalClick = { viewModel.selectGoal(it.id) },
                        onAddGoalClick = {
                            editingGoal = null
                            pendingTemplate = null
                            showGoalForm = true
                        },
                        onTemplateSelected = { template ->
                            editingGoal = null
                            pendingTemplate = template
                            showGoalForm = true
                        },
                        onOpenCurrencyDialog = { showCurrencyDialog = true },
                        onToggleDarkTheme = { viewModel.toggleDarkTheme() },
                        modifier = Modifier
                            .weight(0.46f)
                            .fillMaxHeight(),
                    )

                    VerticalDivider(
                        modifier = Modifier.fillMaxHeight(),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )

                    val selectedGoal = uiState.selectedGoal
                    if (selectedGoal != null) {
                        GoalDetailScreen(
                            goal = selectedGoal,
                            transactions = uiState.selectedTransactions,
                            currencySymbol = uiState.currencySymbol,
                            showBackButton = false,
                            onBack = { viewModel.selectGoal(null) },
                            onAddMoneyClick = { transactionSheetMode = true },
                            onWithdrawClick = { transactionSheetMode = false },
                            onQuickAdd = { amount ->
                                viewModel.addMoney(selectedGoal.id, amount, defaultDepositNote)
                            },
                            onEditGoalClick = {
                                editingGoal = selectedGoal
                                pendingTemplate = null
                                showGoalForm = true
                            },
                            onDeleteGoalConfirmed = { viewModel.deleteGoal(selectedGoal.id) },
                            onDeleteTransaction = { viewModel.deleteTransaction(it) },
                            modifier = Modifier
                                .weight(0.54f)
                                .fillMaxHeight(),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .weight(0.54f)
                                .fillMaxHeight()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.select_goal_prompt),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                // Compact layout: clicked card smoothly expands into the full Goal Detail page
                SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = uiState.selectedGoalId,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(260)) togetherWith
                                fadeOut(animationSpec = tween(220))
                        },
                        label = "savings_card_expand_transition",
                    ) { activeGoalId ->
                        if (activeGoalId == null) {
                            SavingsHomeScreen(
                                uiState = uiState,
                                onGoalClick = { viewModel.selectGoal(it.id) },
                                onAddGoalClick = {
                                    editingGoal = null
                                    pendingTemplate = null
                                    showGoalForm = true
                                },
                                onTemplateSelected = { template ->
                                    editingGoal = null
                                    pendingTemplate = template
                                    showGoalForm = true
                                },
                                onOpenCurrencyDialog = { showCurrencyDialog = true },
                                onToggleDarkTheme = { viewModel.toggleDarkTheme() },
                                sharedTransitionScope = this@SharedTransitionLayout,
                                animatedVisibilityScope = this@AnimatedContent,
                            )
                        } else {
                            val liveGoal = uiState.goals.firstOrNull { it.id == activeGoalId }
                            var lastKnownGoal by remember(activeGoalId) { mutableStateOf(liveGoal) }
                            if (liveGoal != null) {
                                lastKnownGoal = liveGoal
                            }
                            val displayGoal = liveGoal ?: lastKnownGoal
                            if (displayGoal != null) {
                                GoalDetailScreen(
                                    goal = displayGoal,
                                    transactions = if (uiState.selectedGoalId == activeGoalId) {
                                        uiState.selectedTransactions
                                    } else {
                                        emptyList()
                                    },
                                    currencySymbol = uiState.currencySymbol,
                                    showBackButton = true,
                                    onBack = { viewModel.selectGoal(null) },
                                    onAddMoneyClick = { transactionSheetMode = true },
                                    onWithdrawClick = { transactionSheetMode = false },
                                    onQuickAdd = { amount ->
                                        viewModel.addMoney(displayGoal.id, amount, defaultDepositNote)
                                    },
                                    onEditGoalClick = {
                                        editingGoal = displayGoal
                                        pendingTemplate = null
                                        showGoalForm = true
                                    },
                                    onDeleteGoalConfirmed = { viewModel.deleteGoal(displayGoal.id) },
                                    onDeleteTransaction = { viewModel.deleteTransaction(it) },
                                    sharedTransitionScope = this@SharedTransitionLayout,
                                    animatedVisibilityScope = this@AnimatedContent,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showGoalForm) {
            val otherUsedKeys = uiState.goals
                .filter { it.id != editingGoal?.id }
                .map { it.colorKey }
                .toSet()
            GoalFormBottomSheet(
                editingGoal = editingGoal,
                template = pendingTemplate,
                usedColorKeys = otherUsedKeys,
                suggestedColorKey = GoalPalette.firstUnused(otherUsedKeys).key,
                currencySymbol = uiState.currencySymbol,
                onDismiss = {
                    showGoalForm = false
                    editingGoal = null
                    pendingTemplate = null
                },
                onSubmit = { title, target, initialSaved, iconKey, colorKey ->
                    val targetToEdit = editingGoal
                    if (targetToEdit != null) {
                        viewModel.updateGoal(
                            existing = targetToEdit,
                            title = title,
                            targetAmount = target,
                            iconKey = iconKey,
                            colorKey = colorKey,
                        )
                    } else {
                        viewModel.createGoal(
                            title = title,
                            targetAmount = target,
                            initialSavedAmount = initialSaved,
                            iconKey = iconKey,
                            colorKey = colorKey,
                            initialDepositNote = initialDepositNote,
                        )
                    }
                    showGoalForm = false
                    editingGoal = null
                    pendingTemplate = null
                },
            )
        }

        val activeGoalForTx = uiState.selectedGoal
        val isDepositMode = transactionSheetMode
        if (activeGoalForTx != null && isDepositMode != null) {
            TransactionBottomSheet(
                isDeposit = isDepositMode,
                currencySymbol = uiState.currencySymbol,
                maxWithdrawAmount = activeGoalForTx.savedAmount,
                onDismiss = { transactionSheetMode = null },
                onConfirm = { amount, note ->
                    if (isDepositMode) {
                        viewModel.addMoney(activeGoalForTx.id, amount, note)
                    } else {
                        viewModel.withdrawMoney(activeGoalForTx.id, amount, note)
                    }
                    transactionSheetMode = null
                },
            )
        }

        if (showCurrencyDialog) {
            CurrencyPickerDialog(
                selectedSymbol = uiState.currencySymbol,
                onSelect = { viewModel.setCurrencySymbol(it) },
                onDismiss = { showCurrencyDialog = false },
            )
        }
    }
}
