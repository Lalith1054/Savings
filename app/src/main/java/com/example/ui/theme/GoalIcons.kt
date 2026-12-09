package com.example.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BeachAccess
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.ui.graphics.vector.ImageVector

enum class GoalIcon(
    val key: String,
    val label: String,
    val icon: ImageVector,
) {
    TRAVEL_EXPLORE("travel_explore", "Trip", Icons.Rounded.TravelExplore),
    FAVORITE("favorite", "Anniversary", Icons.Rounded.Favorite),
    CAKE("cake", "Birthday", Icons.Rounded.Cake),
    SAVINGS("savings", "Savings", Icons.Rounded.Savings),
    FLIGHT("flight", "Flight", Icons.Rounded.Flight),
    HOME("home", "Home", Icons.Rounded.Home),
    CAR("car", "Car", Icons.Rounded.DirectionsCar),
    TECH("tech", "Tech", Icons.Rounded.LaptopMac),
    EDUCATION("education", "Study", Icons.Rounded.School),
    SHOPPING("shopping", "Shopping", Icons.Rounded.ShoppingBag),
    GIFT("gift", "Gift", Icons.Rounded.CardGiftcard),
    FITNESS("fitness", "Fitness", Icons.Rounded.FitnessCenter),
    PETS("pets", "Pets", Icons.Rounded.Pets),
    MUSIC("music", "Music", Icons.Rounded.MusicNote),
    BEACH("beach", "Holiday", Icons.Rounded.BeachAccess),
    LUXURY("luxury", "Jewelry", Icons.Rounded.Diamond);

    companion object {
        fun fromKey(key: String): GoalIcon =
            entries.firstOrNull { it.key == key } ?: SAVINGS
    }
}
