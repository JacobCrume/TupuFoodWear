package com.jacobcrume.tupufoodwear.presentation.pages

import android.graphics.Matrix
import android.graphics.RectF
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.FilledIconButton
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Shapes
import androidx.wear.compose.material3.Text
import com.jacobcrume.tupufoodwear.presentation.Dish
import com.jacobcrume.tupufoodwear.presentation.Meal
import com.jacobcrume.tupufoodwear.presentation.pages.mealDishList
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toPath
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.text.style.TextAlign
import androidx.wear.compose.material3.EdgeButton
import androidx.wear.compose.material3.EdgeButtonDefaults
import androidx.wear.compose.material3.EdgeButtonSize


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DishDetailScreen(dish: Dish, onEdgeButtonClicked: () -> Unit = {}) {
    val listState = rememberScalingLazyListState()

    // By default, ScreenScaffold will handle transitions showing/hiding ScrollIndicator,
    // showing/hiding/scrolling away TimeText and optionally hosting the EdgeButton.
    ScreenScaffold(
        scrollState = listState,
        contentPadding = PaddingValues(start = 8.dp, end = 8.dp),
        edgeButton = {
            EdgeButton(
                modifier =
                    Modifier.scrollable(
                        listState,
                        orientation = Orientation.Vertical,
                        reverseDirection = true,
                        // An overscroll effect should be applied to the EdgeButton for proper
                        // scrolling behavior.
                        overscrollEffect = rememberOverscrollEffect(),
                    ),
                onClick = onEdgeButtonClicked,
                buttonSize = EdgeButtonSize.Small,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }
        },
    ) { contentPadding ->
        ScalingLazyColumn(
            state = listState,
            contentPadding = PaddingValues(top = contentPadding.calculateTopPadding(), start = 12.dp, end = 12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                val rawPath = MaterialShapes.Cookie9Sided.toPath().asAndroidPath()
                val color = MaterialTheme.colorScheme.primary
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .drawWithCache {
                            val tmpBounds = RectF()
                            val tmpMatrix = Matrix()
                            onDrawBehind {
                                rawPath.computeBounds(tmpBounds, true)
                                if (tmpBounds.width() == 0f || tmpBounds.height() == 0f) return@onDrawBehind
                                val scale = size.minDimension /
                                        maxOf(tmpBounds.width(), tmpBounds.height())
                                val dx = size.width / 2f - (tmpBounds.centerX() * scale)
                                val dy = size.height / 2f - (tmpBounds.centerY() * scale)
                                tmpMatrix.reset()
                                tmpMatrix.postScale(scale, scale)
                                tmpMatrix.postTranslate(dx, dy)
                                rawPath.transform(tmpMatrix)
                                drawPath(rawPath.asComposePath(), color = color)
                            }
                        }
                ) {
                    val icon = ICON_CANDIDATES[(dish.name.hashCode().and(0x7fffffff)) % ICON_CANDIDATES.size]
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.Center)
                    )
                }
            }

            item {
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 8.dp),
                    textAlign = TextAlign.Center
                )
            }

            item {
                Text(
                    text = dish.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 12.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}