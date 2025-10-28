package com.jacobcrume.tupufoodwear.presentation.pages

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BakeryDining
import androidx.compose.material.icons.rounded.BreakfastDining
import androidx.compose.material.icons.rounded.BrunchDining
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DinnerDining
import androidx.compose.material.icons.rounded.EggAlt
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.KebabDining
import androidx.compose.material.icons.rounded.LocalPizza
import androidx.compose.material.icons.rounded.LunchDining
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.RamenDining
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.SoupKitchen
import androidx.compose.material.icons.rounded.TakeoutDining
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.ScalingLazyListScope
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.FilledIconButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.jacobcrume.tupufoodwear.presentation.Dish
import com.jacobcrume.tupufoodwear.presentation.Meal
import com.jacobcrume.tupufoodwear.presentation.Settings
import com.jacobcrume.tupufoodwear.presentation.getMenu
import java.time.LocalDateTime
import java.util.Locale

val ICON_CANDIDATES = listOf(
    Icons.Rounded.BakeryDining,
    Icons.Rounded.BreakfastDining,
    Icons.Rounded.BrunchDining,
    Icons.Rounded.DinnerDining,
    Icons.Rounded.EggAlt,
    Icons.Rounded.Fastfood,
    Icons.Rounded.KebabDining,
    Icons.Rounded.LocalPizza,
    Icons.Rounded.LunchDining,
    Icons.Rounded.RamenDining,
    Icons.Rounded.RiceBowl,
    Icons.Rounded.Coffee,
    Icons.Rounded.SoupKitchen,
    Icons.Rounded.TakeoutDining,
)

@Composable
fun HomeScreen(
    onQrClick: () -> Unit,
    onDishClick: (String) -> Unit,
    onLogoutClick: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(LocalContext.current))
) {
    val listState = rememberScalingLazyListState()
    val meals by viewModel.meals.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // By default, ScreenScaffold will handle transitions showing/hiding ScrollIndicator,
    // showing/hiding/scrolling away TimeText and optionally hosting the EdgeButton.
    ScreenScaffold(
        scrollState = listState,
        contentPadding = PaddingValues(start = 8.dp, end = 8.dp),
    ) { contentPadding ->
        ScalingLazyColumn(
            state = listState,
            contentPadding = contentPadding,
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                FilledIconButton(
                    onClick = onQrClick,
                    enabled = true,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = "QR Code",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            if (isLoading || meals == null) {
                item {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                for (meal in meals!!) {
                    mealDishList(meal, onDishClick)
                }
            }

            item {
                Button(
                    modifier = Modifier.padding(top = 8.dp),
                    onClick = onLogoutClick,
                    colors = ButtonDefaults.childButtonColors()
                ) {
                    Text(
                        text = "Logout",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}


// Make this a ScalingLazyListScope extension so its children are real list items that scale
fun ScalingLazyListScope.mealDishList(meal: Meal, onDishClick: (String) -> Unit) {
    // Section header
    item {
        Text(
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
                .fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary,
            text = meal.type.toString().lowercase()
                .replaceFirstChar { it.titlecase(Locale.getDefault()) },
            style = MaterialTheme.typography.titleMedium
        )
    }

    // Children rows — emitted as real list items, so they scale/curve/scroll like any other
    items(
        count = meal.dishes.size,
    ) { index ->
        val dish = meal.dishes[index]
        // Deterministic mapping from dish identity to icon so it remains stable across
        // compose destruction/recreation. Use .hashCode() and mask sign bit to avoid negative.
        val icon = ICON_CANDIDATES[(dish.name.hashCode().and(0x7fffffff)) % ICON_CANDIDATES.size]

        DishItem(dish = dish, icon = icon, onDishClick)
    }
}

@Composable
private fun DishItem(dish: Dish, icon: ImageVector, onDishClick: (String) -> Unit = {}) {
    Button(
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            onDishClick(dish.name)
        },
        colors = ButtonDefaults.filledTonalButtonColors(),
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = "meal icon",
            )
        },
        label = {
            Text(
                text = dish.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    )
}