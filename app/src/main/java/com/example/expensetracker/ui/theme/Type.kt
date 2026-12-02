package com.example.expensetracker.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.expensetracker.R

// Baloo 2 is one variable font file (weights 400–800). Android reads its weight axis from API 26;
// on 24 and 25 every weight draws as Regular, which stays readable.
@OptIn(ExperimentalTextApi::class)
private fun baloo(weight: FontWeight) = Font(
    R.font.baloo2,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

val Baloo2 = FontFamily(
    baloo(FontWeight.Normal),
    baloo(FontWeight.Medium),
    baloo(FontWeight.SemiBold),
    baloo(FontWeight.Bold),
    baloo(FontWeight.ExtraBold),
)

// Baloo's own line box is 1.6em tall, with the extra room above the letters (for Devanagari marks).
// Every style sets its line height and trims that box, so text sits centred in rows, chips and buttons.
private fun style(size: TextUnit, weight: FontWeight, lineHeight: TextUnit, letterSpacing: TextUnit = 0.sp) = TextStyle(
    fontFamily = Baloo2,
    fontSize = size,
    fontWeight = weight,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
)

/**
 * Every text in the app uses one of these. Colour is set where the text is drawn; size, weight and
 * line height come from here, so screens never set a font size of their own.
 */
object AppType {
    /** The hero amount: "Free to spend", a month's spending, the payment being sorted. */
    val Money = style(50.sp, FontWeight.ExtraBold, 56.sp, (-0.02).em)
    /** Every screen's title, top-level ("Activity") and inner ("Preferences"). */
    val PageTitle = style(28.sp, FontWeight.ExtraBold, 34.sp, (-0.01).em)
    /** Bottom sheets and dialogs. */
    val SheetTitle = style(22.sp, FontWeight.Bold, 28.sp)
    /** A section of a page: "Cash flow this month", "Security". Normal case, never capitals. */
    val Section = style(19.sp, FontWeight.Bold, 24.sp)
    /** A row's name: a payee, a category, a setting. */
    val Item = style(16.5.sp, FontWeight.SemiBold, 22.sp)
    /** A row's amount, and other numbers that sit beside an [Item]. */
    val Amount = style(17.sp, FontWeight.Bold, 22.sp)
    /** Sentences: explanations, onboarding, dialog messages. */
    val Body = style(15.5.sp, FontWeight.Normal, 22.sp)
    /** The line under a row's name ("Food & Dining · UPI"), and other small secondary text. */
    val Meta = style(14.sp, FontWeight.Medium, 19.sp)
    /** Labels above a field or value ("Free to spend", "Payment method"). */
    val Label = style(14.sp, FontWeight.SemiBold, 18.sp)
    /** The smallest text: chart axes, the bottom bar, badges. */
    val Caption = style(12.5.sp, FontWeight.SemiBold, 16.sp)
    /** Filled and outlined buttons. */
    val Button = style(17.sp, FontWeight.Bold, 22.sp)
    /** Tappable gold text ("Manage", "Turn on notifications"). */
    val Action = style(15.5.sp, FontWeight.Bold, 20.sp)
    /** Filter and choice chips. */
    val Chip = style(14.5.sp, FontWeight.SemiBold, 19.sp)
    /** Tabs (Spending | Income, Month | Year | Range); the chosen one is drawn ExtraBold. */
    val Tab = style(17.sp, FontWeight.SemiBold, 22.sp)
}

// Material components (text fields, dialogs, menus, snackbars, date pickers) read these roles.
val Typography = Typography(
    displayLarge = AppType.Money,
    displayMedium = AppType.Money.copy(fontSize = 42.sp, lineHeight = 48.sp),
    displaySmall = AppType.Money.copy(fontSize = 34.sp, lineHeight = 40.sp),
    headlineLarge = AppType.PageTitle.copy(fontSize = 30.sp, lineHeight = 36.sp),
    headlineMedium = AppType.PageTitle,
    headlineSmall = AppType.SheetTitle,
    titleLarge = AppType.SheetTitle,
    titleMedium = AppType.Item,
    titleSmall = AppType.Label,
    bodyLarge = style(16.sp, FontWeight.Normal, 22.sp),
    bodyMedium = AppType.Body,
    bodySmall = AppType.Meta,
    labelLarge = AppType.Action,
    labelMedium = AppType.Label,
    labelSmall = AppType.Caption,
)
