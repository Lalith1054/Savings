package com.example.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.SavingsGoalEntity
import com.example.ui.formatSavingsAmount
import com.example.ui.theme.GoalIcon
import com.example.ui.theme.GoalPalette
import com.example.ui.theme.LocalSavingsDarkTheme

@OptIn(ExperimentalSharedTransitionApi::class)
val GoalCardBoundsTransform = BoundsTransform { _: Rect, _: Rect ->
    spring(
        dampingRatio = 0.86f,
        stiffness = Spring.StiffnessMediumLow,
    )
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun GoalBandCard(
    goal: SavingsGoalEntity,
    currencySymbol: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
    val isDark = LocalSavingsDarkTheme.current
    val palette = GoalPalette.fromKey(goal.colorKey)
    val iconSpec = GoalIcon.fromKey(goal.iconKey)
    val containerColor = palette.containerColor(isDark)
    val inkColor = palette.contentColor(isDark)

    val remaining = (goal.targetAmount - goal.savedAmount).coerceAtLeast(0L)
    val isCompleted = goal.savedAmount >= goal.targetAmount

    val containerModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "goal_surface_${goal.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = GoalCardBoundsTransform,
                resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
            )
        }
    } else {
        modifier
    }

    val iconSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                state = rememberSharedContentState(key = "goal_icon_${goal.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = GoalCardBoundsTransform,
            )
        }
    } else {
        Modifier
    }

    val titleSharedModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "goal_title_${goal.id}"),
                animatedVisibilityScope = animatedVisibilityScope,
                boundsTransform = GoalCardBoundsTransform,
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = containerModifier
            .fillMaxWidth()
            .height(192.dp)
            .background(containerColor)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("goal_card_${goal.id}"),
    ) {
        // Subtle selection bar on wide two-pane layouts
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(5.dp)
                    .height(120.dp)
                    .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                    .background(inkColor),
            )
        }

        // Top-left: Heavy Libre Franklin Black Italic target amount + Bold Italic saved/left row
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 18.dp, top = 14.dp, end = 84.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = formatSavingsAmount(goal.targetAmount, currencySymbol),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 46.sp,
                    lineHeight = 48.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = (-1.4).sp,
                ),
                color = inkColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = formatSavingsAmount(goal.savedAmount, currencySymbol),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = (-0.4).sp,
                    ),
                    color = inkColor,
                    maxLines = 1,
                )

                if (isCompleted) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = stringResource(R.string.goal_reached_label),
                            tint = inkColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.goal_reached_label),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                lineHeight = 22.sp,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic,
                                letterSpacing = (-0.3).sp,
                            ),
                            color = inkColor,
                            maxLines = 1,
                        )
                    }
                } else {
                    Text(
                        text = stringResource(
                            R.string.amount_left_format,
                            formatSavingsAmount(remaining, currencySymbol),
                        ),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 20.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            letterSpacing = (-0.4).sp,
                        ),
                        color = inkColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Top-right: Material Symbols Rounded Filled icon
        Icon(
            imageVector = iconSpec.icon,
            contentDescription = iconSpec.label,
            tint = inkColor,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 18.dp, end = 18.dp)
                .then(iconSharedModifier)
                .size(44.dp),
        )

        // Bottom-right: Libre Franklin Black Italic goal title pinned cleanly to bottom-right
        Text(
            text = goal.title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 22.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                letterSpacing = (-0.4).sp,
            ),
            color = inkColor,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(start = 24.dp, end = 16.dp, bottom = 8.dp)
                .then(titleSharedModifier),
        )
    }
}
