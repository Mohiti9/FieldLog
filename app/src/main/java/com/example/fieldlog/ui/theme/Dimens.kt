package com.example.fieldlog.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object VisitSyncTokens {
    val Hairline = 1.dp
    val StrokeMedium = 2.dp
    val SpaceXSmall = 4.dp
    val SpaceSmall = 8.dp
    val SpaceMedium = 12.dp
    val SpaceLarge = 16.dp
    val SpaceXLarge = 24.dp
    val SpaceXXLarge = 32.dp
    val SpaceXXXLarge = 48.dp
    val Space6 = 6.dp
    val Space7 = 7.dp
    val Space10 = 10.dp
    val Space11 = 11.dp
    val Space14 = 14.dp
    val Space18 = 18.dp
    val Space20 = 20.dp
    val Space30 = 30.dp
    val Space34 = 34.dp
    val IconSmall = 18.dp
    val IconMedium = 20.dp
    val IconLarge = 40.dp
    val PhotoPreviewHeight = 220.dp
    val PhotoSheetMaxHeight = 320.dp
    val VisitGridCompactMin = 300.dp
    val VisitGridExpandedMin = 340.dp
}

data class VisitSyncDimensions(
    val pageHorizontal: Dp,
    val pageVertical: Dp,
    val contentMaxWidth: Dp,
    val sectionGap: Dp,
    val cardPadding: Dp,
    val cardCorner: Dp,
    val controlHeight: Dp,
    val compact: Boolean
)

private val CompactDimensions = VisitSyncDimensions(
    pageHorizontal = 20.dp,
    pageVertical = 16.dp,
    contentMaxWidth = 560.dp,
    sectionGap = 18.dp,
    cardPadding = 16.dp,
    cardCorner = 22.dp,
    controlHeight = 52.dp,
    compact = true
)

private val ExpandedDimensions = VisitSyncDimensions(
    pageHorizontal = 32.dp,
    pageVertical = 24.dp,
    contentMaxWidth = 760.dp,
    sectionGap = 24.dp,
    cardPadding = 22.dp,
    cardCorner = 26.dp,
    controlHeight = 56.dp,
    compact = false
)

val LocalVisitSyncDimensions = staticCompositionLocalOf { CompactDimensions }

@Composable
fun ProvideVisitSyncDimensions(content: @Composable () -> Unit) {
    val expanded = LocalConfiguration.current.screenWidthDp >= 600
    CompositionLocalProvider(
        LocalVisitSyncDimensions provides if (expanded) ExpandedDimensions else CompactDimensions,
        content = content
    )
}
