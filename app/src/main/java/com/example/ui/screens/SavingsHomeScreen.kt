package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pending
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.SavingsGoalEntity
import com.example.ui.GoalTemplate
import com.example.ui.SavingsUiState
import com.example.ui.components.GoalBandCard
import com.example.ui.formatSavingsAmount
import com.example.ui.theme.GoalIcon
import com.example.ui.theme.GoalPalette
import com.example.ui.theme.LocalSavingsDarkTheme

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SavingsHomeScreen(
    uiState: SavingsUiState,
    onGoalClick: (SavingsGoalEntity) -> Unit,
    onAddGoalClick: () -> Unit,
    onTemplateSelected: (GoalTemplate) -> Unit,
    onOpenCurrencyDialog: () -> Unit,
    onToggleDarkTheme: () -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        if (!uiState.isLoading && uiState.goals.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
            ) {
                SavingsHeader(
                    totalSaved = uiState.totalSaved,
                    goalCount = uiState.goals.size,
                    currencySymbol = uiState.currencySymbol,
                    isDarkTheme = uiState.isDarkTheme,
                    onAddGoalClick = onAddGoalClick,
                    onOpenCurrencyDialog = onOpenCurrencyDialog,
                    onToggleDarkTheme = onToggleDarkTheme,
                )

                EmptySavingsState(
                    onTemplateSelected = onTemplateSelected,
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
                    .testTag("savings_goal_list"),
                contentPadding = PaddingValues(bottom = 28.dp),
            ) {
                item(key = "savings_header") {
                    SavingsHeader(
                        totalSaved = uiState.totalSaved,
                        goalCount = uiState.goals.size,
                        currencySymbol = uiState.currencySymbol,
                        isDarkTheme = uiState.isDarkTheme,
                        onAddGoalClick = onAddGoalClick,
                        onOpenCurrencyDialog = onOpenCurrencyDialog,
                        onToggleDarkTheme = onToggleDarkTheme,
                    )
                }

                items(
                    items = uiState.goals,
                    key = { it.id },
                ) { goal ->
                    GoalBandCard(
                        goal = goal,
                        currencySymbol = uiState.currencySymbol,
                        isSelected = uiState.selectedGoalId == goal.id,
                        onClick = { onGoalClick(goal) },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                    )
                }
            }
        }
    }
}

@Composable
private fun SavingsHeader(
    totalSaved: Long,
    goalCount: Int,
    currencySymbol: String,
    isDarkTheme: Boolean,
    onAddGoalClick: () -> Unit,
    onOpenCurrencyDialog: () -> Unit,
    onToggleDarkTheme: () -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(start = 18.dp, end = 10.dp, top = 8.dp, bottom = 14.dp),
    ) {
        // Top-right Add Circle + Filled Three-Dot Circle action icons matching mockup
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onAddGoalClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("add_goal_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddCircle,
                    contentDescription = stringResource(R.string.add_goal_cd),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(28.dp),
                )
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("more_options_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pending,
                        contentDescription = stringResource(R.string.more_options_cd),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(28.dp),
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    if (goalCount > 0) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(
                                        R.string.total_saved_summary,
                                        formatSavingsAmount(totalSaved, currencySymbol),
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            onClick = { menuExpanded = false },
                            enabled = false,
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.display_format_menu_item),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Payments,
                                contentDescription = null,
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onOpenCurrencyDialog()
                        },
                        modifier = Modifier.testTag("currency_settings_menu_item"),
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(
                                    if (isDarkTheme) {
                                        R.string.switch_to_light_mode
                                    } else {
                                        R.string.switch_to_dark_mode
                                    },
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (isDarkTheme) {
                                    Icons.Rounded.LightMode
                                } else {
                                    Icons.Rounded.DarkMode
                                },
                                contentDescription = null,
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleDarkTheme()
                        },
                        modifier = Modifier.testTag("theme_toggle_menu_item"),
                    )
                }
            }
        }

        // Generous white breathing space matching the mockup's upper canvas
        Spacer(modifier = Modifier.height(104.dp))

        Text(
            text = stringResource(R.string.savings_header_title),
            style = MaterialTheme.typography.displaySmall.copy(
                fontSize = 40.sp,
                lineHeight = 44.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Normal,
                letterSpacing = (-1.0).sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptySavingsState(
    onTemplateSelected: (GoalTemplate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalSavingsDarkTheme.current
    val templates = listOf(
        GoalTemplate(
            title = stringResource(R.string.template_goa_trip),
            targetAmount = 7000L,
            initialSaved = 0L,
            iconKey = GoalIcon.TRAVEL_EXPLORE.key,
            colorKey = GoalPalette.BLUSH_PINK.key,
        ),
        GoalTemplate(
            title = stringResource(R.string.template_anniversary),
            targetAmount = 7000L,
            initialSaved = 0L,
            iconKey = GoalIcon.FAVORITE.key,
            colorKey = GoalPalette.SOFT_LAVENDER.key,
        ),
        GoalTemplate(
            title = stringResource(R.string.template_birthday),
            targetAmount = 7000L,
            initialSaved = 0L,
            iconKey = GoalIcon.CAKE.key,
            colorKey = GoalPalette.MATCHA_MINT.key,
        ),
        GoalTemplate(
            title = stringResource(R.string.template_emergency),
            targetAmount = 15000L,
            initialSaved = 0L,
            iconKey = GoalIcon.SAVINGS.key,
            colorKey = GoalPalette.SKY_MIST.key,
        ),
    )

    Column(
        modifier = modifier
            .padding(horizontal = 28.dp, vertical = 24.dp)
            .testTag("empty_savings_state"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(GoalPalette.SOFT_LAVENDER.containerColor(isDark)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Savings,
                contentDescription = null,
                tint = GoalPalette.SOFT_LAVENDER.contentColor(isDark),
                modifier = Modifier.size(42.dp),
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = stringResource(R.string.empty_state_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.empty_state_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(28.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            templates.forEach { template ->
                val palette = GoalPalette.fromKey(template.colorKey)
                val icon = GoalIcon.fromKey(template.iconKey)
                Surface(
                    onClick = { onTemplateSelected(template) },
                    shape = RoundedCornerShape(16.dp),
                    color = palette.containerColor(isDark),
                    modifier = Modifier.testTag("template_chip_${template.iconKey}"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = icon.icon,
                            contentDescription = null,
                            tint = palette.contentColor(isDark),
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = template.title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic,
                            ),
                            color = palette.contentColor(isDark),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
    }
}
