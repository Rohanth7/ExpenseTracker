package com.example.expensetracker.ui.screens.onboarding

import android.Manifest
import android.app.Activity
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import com.example.expensetracker.data.defaults.DefaultCategories
import com.example.expensetracker.ui.components.*
import com.example.expensetracker.ui.mascot.LocalMascotEnabled
import com.example.expensetracker.ui.mascot.Mascot
import com.example.expensetracker.ui.mascot.MascotMood
import com.example.expensetracker.ui.screens.settings.RestoreConfirmDialog
import com.example.expensetracker.ui.theme.*
import com.example.expensetracker.ui.util.AmountCalculator
import com.example.expensetracker.ui.util.parseLimitInput
import com.example.expensetracker.ui.util.NotificationAccessUtil
import com.example.expensetracker.ui.util.SmsPermissionUtil
import com.example.expensetracker.ui.util.rupees
import com.example.expensetracker.ui.util.rememberTrackingStatus

private enum class Step { Welcome, Sms, Notifications, Alerts, Income }

/**
 * First-run setup: explains each permission before Android asks for it, then takes an optional
 * monthly income. Every step can be skipped; Settings → Auto-tracking can turn things on later.
 *
 * [onFinish] receives the monthly income, or null if the user skipped it (or it came from a backup).
 * The Welcome step can restore a backup file for people moving phones; setup then carries on with
 * the permission steps, which a new phone still needs.
 */
@Composable
fun OnboardingScreen(onFinish: (monthlyIncome: Double?) -> Unit, viewModel: OnboardingViewModel = viewModel()) {
    val context = LocalContext.current
    val restored = viewModel.restored
    val busy = viewModel.busy
    // A backup with an income needs nothing more; one without categories gets the starter set.
    val skipIncome = restored?.hasIncome == true
    val activity = context as? Activity
    val steps = remember {
        buildList {
            add(Step.Welcome); add(Step.Sms); add(Step.Notifications)
            // Android 12 and lower don't need a runtime permission to show notifications.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Step.Alerts)
            add(Step.Income)
        }
    }
    // Reopened after a restore: the restore is done, so start at the first permission step.
    var index by rememberSaveable { mutableIntStateOf(if (restored != null) 1 else 0) }
    val step = steps[index]
    val next = { if (index < steps.lastIndex) index++ }
    BackHandler(enabled = index > 0) { index-- }

    val tracking = rememberTrackingStatus()

    var smsDeniedForGood by rememberSaveable { mutableStateOf(false) }
    val smsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        tracking.refresh()
        // After a denial with "don't ask again" (or a second denial), Android won't show the
        // prompt anymore, so the button has to send the user to App info instead.
        smsDeniedForGood = !granted && activity != null &&
            !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.RECEIVE_SMS)
        if (granted) next()
    }

    var alertsGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }
    val alertsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        alertsGranted = granted
        next()
    }

    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.pick(uri)
    }
    LaunchedEffect(viewModel.justRestored) {
        if (!viewModel.justRestored) return@LaunchedEffect
        if (step == Step.Welcome) next()
        viewModel.restoreShown()
    }

    val mascotEnabled = LocalMascotEnabled.current
    var incomeText by rememberSaveable { mutableStateOf("") }
    val parsedIncome = remember(incomeText) { parseLimitInput(incomeText) }
    val incomeShown = remember(incomeText) { AmountCalculator.previewText(incomeText, parsedIncome) }

    // imePadding keeps Finish above the keyboard on the income step.
    Column(
        modifier = Modifier.fillMaxSize().background(Canvas).systemBarsPadding().imePadding()
            .padding(horizontal = ScreenPadding).padding(top = 8.dp, bottom = 16.dp)
    ) {
        // Centred in the space above the buttons when it fits; scrolls when it doesn't.
        BoxWithConstraints(Modifier.weight(1f)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight),
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(8.dp))
            when (step) {
                Step.Welcome -> {
                    Stage(Modifier.height(210.dp)) {
                        if (mascotEnabled) Mascot(MascotMood.Happy, Modifier.width(150.dp))
                        else Icon(Icons.Rounded.Savings, null, tint = Gold, modifier = Modifier.size(96.dp))
                    }
                    Headline("Your spending, ", "tracked automatically")
                    Lead("Thriftpot logs your payments from bank SMS and UPI apps, so you don't have to.")
                    Features {
                        Feature(Icons.Rounded.Sms, Sky, SkySoft, "Logs payments by itself", "Bank SMS, and GPay, PhonePe and Paytm alerts")
                        Feature(Icons.Rounded.AutoAwesome, Gold, GoldSoft, "Sorts them for you", "Picks a category and learns as you go")
                        Feature(Icons.Rounded.Lock, Mint, MintSoft, "Private by design", "No account, no ads, no loans. It all stays on this phone")
                    }
                    viewModel.restoreError?.let { Text(it, style = AppType.Meta, color = Pink, modifier = Modifier.padding(top = 12.dp)) }
                }
                Step.Sms -> {
                    Stage { SmsDemo(mascotEnabled) }
                    Headline("Log payments from ", "bank SMS")
                    Lead("When your bank texts you about a payment, Thriftpot notes the amount and who you paid.")
                    Pills("OTPs ignored", "Personal texts ignored", "Nothing uploaded")
                    if (tracking.status.sms) StatusPill("SMS access is on")
                }
                Step.Notifications -> {
                    Stage { UpiDemo(mascotEnabled) }
                    Headline("Catch ", "UPI payments", " from GPay and PhonePe")
                    Lead("Some UPI payments only show up as an app notification. Android needs your OK for Thriftpot to see them.")
                    if (tracking.status.notifications) StatusPill("Notification access is on") else {
                        Features {
                            NumberedStep(1, "Tap the button below")
                            NumberedStep(2, "Find Thriftpot and turn on the switch")
                            NumberedStep(3, "Come back here")
                        }
                        RestrictedHelp()
                    }
                    Pills("Only payment and bank apps", "Chats are never read")
                }
                Step.Alerts -> {
                    Stage { AlertDemo(mascotEnabled) }
                    Headline("Sort a payment ", "in one tap")
                    Lead("Right after you pay, Thriftpot asks what it was for. It also warns you before a budget runs out.")
                    if (alertsGranted) StatusPill("Alerts are on")
                }
                Step.Income -> {
                    if (mascotEnabled) {
                        Mascot(MascotMood.Happy, Modifier.width(104.dp).align(Alignment.CenterHorizontally))
                        Spacer(Modifier.height(4.dp))
                    }
                    if (restored != null && skipIncome) {
                        Headline("You're ", "all set")
                        Lead("Restored from your backup: ${restored.summary}. You can change anything later in Settings.")
                        if (!restored.hadCategories) StarterCategories()
                    } else {
                        Headline("What's your ", "monthly income", "?")
                        Lead("Optional. Home uses it to show what's still free to spend this month.")
                        restored?.let { Lead("Restored from your backup: ${it.summary}.") }
                        Spacer(Modifier.height(18.dp))
                        OutlinedTextField(
                            value = incomeText,
                            onValueChange = { incomeText = it },
                            label = { Text("Monthly income (₹)") },
                            singleLine = true,
                            textStyle = AppType.PageTitle.copy(textAlign = TextAlign.Center),
                            isError = incomeText.isNotBlank() && parsedIncome == null,
                            // "50000", not "50,000": on a comma-decimal phone that's ₹50.
                            supportingText = when {
                                incomeText.isNotBlank() && parsedIncome == null -> {{ Text("Enter an amount like 50000") }}
                                incomeShown != null -> {{ Text(incomeShown, style = AppType.Meta, color = Muted) }}
                                else -> null
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = FieldShape, colors = fieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (restored?.hadCategories != true) StarterCategories()
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        }

        ProgressDots(count = steps.size, current = index, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(14.dp))
        when (step) {
            Step.Welcome -> {
                PrimaryButton("Get started", onClick = next, enabled = !busy)
                RestoreAction(busy) {
                    // Drive restore needs the app's Google sign-in client registered first (Play launch work).
                    if (!busy) restoreLauncher.launch(arrayOf("application/json", "*/*"))
                }
            }
            Step.Sms -> if (tracking.status.sms) PrimaryButton("Continue", onClick = next) else {
                PrimaryButton(if (smsDeniedForGood) "Open app settings" else "Allow SMS access", onClick = {
                    if (smsDeniedForGood) SmsPermissionUtil.openSettings(context)
                    else smsLauncher.launch(Manifest.permission.RECEIVE_SMS)
                })
                SkipAction("Not now", onClick = next)
            }
            Step.Notifications -> if (tracking.status.notifications) PrimaryButton("Continue", onClick = next) else {
                PrimaryButton("Turn on notification access", onClick = { NotificationAccessUtil.openSettings(context) })
                SkipAction("Not now", onClick = next)
            }
            Step.Alerts -> if (alertsGranted) PrimaryButton("Continue", onClick = next) else {
                PrimaryButton("Allow alerts", onClick = { alertsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) })
                SkipAction("Not now", onClick = next)
            }
            Step.Income -> if (skipIncome) {
                PrimaryButton("Finish", onClick = { onFinish(null) })
            } else {
                val incomeInvalid = incomeText.isNotBlank() && parsedIncome == null
                PrimaryButton("Finish", onClick = { onFinish(parsedIncome?.takeIf { it > 0 }) }, enabled = !incomeInvalid)
                SkipAction("Skip", onClick = { onFinish(null) })
            }
        }
    }

    // Nothing is replaced until the user has seen what the backup holds.
    viewModel.pending?.let { RestoreConfirmDialog(data = it, fromDrive = false, onConfirm = viewModel::confirm, onDismiss = viewModel::cancel) }
}

@Composable
private fun ProgressDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(count) { i ->
            Box(
                Modifier.height(5.dp).width(if (i == current) 18.dp else 5.dp).clip(CircleShape)
                    .background(if (i == current) Gold else Hairline)
            )
        }
    }
}

/** The picture at the top of a step: a soft panel that shows what the step does. */
@Composable
private fun ColumnScope.Stage(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    CompositionLocalProvider(LocalCardColor provides Field) {
        Column(
            modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(Paper, Canvas)))
                .padding(horizontal = 18.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            content = content
        )
    }
    Spacer(Modifier.height(22.dp))
}

/** The step's title, centred, with its key words in gold. */
@Composable
private fun Headline(before: String, gold: String, after: String = "") {
    Text(
        buildAnnotatedString {
            append(before)
            withStyle(SpanStyle(color = Gold)) { append(gold) }
            append(after)
        },
        style = AppType.PageTitle, color = Ink, textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().semantics { heading() }
    )
    Spacer(Modifier.height(10.dp))
}

/** One or two sentences under the title. */
@Composable
private fun Lead(text: String) {
    Text(text, style = AppType.Body, color = InkSoft, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp))
}

@Composable
private fun Features(content: @Composable ColumnScope.() -> Unit) {
    Spacer(Modifier.height(22.dp))
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
}

/** An icon in a tinted tile, a bold line and a short one under it. */
@Composable
private fun Feature(icon: ImageVector, tint: Color, tile: Color, title: String, line: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(tile), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = AppType.Item, color = Ink)
            Text(line, style = AppType.Meta, color = Muted)
        }
    }
}

@Composable
private fun NumberedStep(number: Int, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(GoldSoft), contentAlignment = Alignment.Center) {
            Text("$number", style = AppType.Action, color = Gold)
        }
        Spacer(Modifier.width(14.dp))
        Text(text, style = AppType.Item, color = Ink, modifier = Modifier.weight(1f))
    }
}

/** Small reassurances, each with a mint tick. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Pills(vararg items: String) {
    Spacer(Modifier.height(20.dp))
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { text ->
            Row(
                Modifier.clip(CircleShape).background(MintSoft).padding(start = 10.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = Mint, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(text, style = AppType.Chip, color = Ink)
            }
        }
    }
}

@Composable
private fun ColumnScope.StatusPill(text: String) {
    Spacer(Modifier.height(20.dp))
    Row(
        Modifier.align(Alignment.CenterHorizontally).clip(CircleShape).background(MintSoft).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Mint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = AppType.Action, color = Mint)
    }
}

/** The switch is greyed out for apps installed outside the Play Store until restricted settings are allowed. */
@Composable
private fun ColumnScope.RestrictedHelp() {
    var open by rememberSaveable { mutableStateOf(false) }
    Spacer(Modifier.height(14.dp))
    TextAction(if (open) "Switch greyed out?" else "Switch greyed out? See how", { open = !open }, color = GoldInk,
        modifier = Modifier.align(Alignment.CenterHorizontally))
    AnimatedVisibility(open) {
        Text(
            "Open App info for Thriftpot, tap ⋮ at the top and choose \"Allow restricted settings\". Then try the switch again.",
            style = AppType.Meta, color = Muted, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp, start = 12.dp, end = 12.dp)
        )
    }
}

/** "Thriftpot logs it", between a message and the payment it becomes. */
@Composable
private fun ColumnScope.LogsIt(mascotEnabled: Boolean) {
    Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (mascotEnabled) Mascot(MascotMood.Happy, Modifier.width(26.dp))
        else Icon(Icons.Rounded.ArrowDownward, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Thriftpot logs it", style = AppType.Label, color = GoldInk)
    }
}

@Composable
private fun LoggedPayment(payee: String, line: String, amount: Double) {
    MCard(padding = PaddingValues(horizontal = 14.dp)) {
        AccentRow(accent = Gold, title = payee, subtitle = line, trailing = rupees(amount))
    }
}

/** What the SMS step does, shown with a made-up message. */
@Composable
private fun ColumnScope.SmsDemo(mascotEnabled: Boolean) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp)).background(Field).padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text("AX-HDFCBK", style = AppType.Caption, color = Muted)
        Spacer(Modifier.height(2.dp))
        Text("Rs 486.00 debited from a/c **1234 to SWIGGY on 12-Nov", style = AppType.Body, color = Ink)
    }
    LogsIt(mascotEnabled)
    LoggedPayment("Swiggy", "Food & Dining · today", 486.0)
}

/** A payment app's notification, like the ones only notification access can see. */
@Composable
private fun ColumnScope.UpiDemo(mascotEnabled: Boolean) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Field).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(Color(0xFF5F259F)), contentAlignment = Alignment.Center) {
            Text("Pe", style = AppType.Label, color = Color.White)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("PhonePe · now", style = AppType.Caption, color = Muted)
            Text("₹250 paid to Chai Point", style = AppType.Item, color = Ink)
        }
    }
    LogsIt(mascotEnabled)
    LoggedPayment("Chai Point", "Food & Dining · UPI", 250.0)
}

/** The notification that comes after a payment, with its category buttons, and a budget warning. */
@Composable
private fun ColumnScope.AlertDemo(mascotEnabled: Boolean) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Field).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (mascotEnabled) Mascot(MascotMood.Happy, Modifier.width(20.dp))
            else Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Thriftpot · now", style = AppType.Caption, color = Muted)
        }
        Spacer(Modifier.height(6.dp))
        Text("₹486 paid to Swiggy", style = AppType.Item, color = Ink)
        Text("What was it for?", style = AppType.Meta, color = Muted)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("🍔 Food", "🛒 Groceries", "🛍️ Shopping").forEachIndexed { i, label ->
                Text(
                    label, style = AppType.Chip, color = if (i == 0) Deep else Ink, maxLines = 1,
                    modifier = Modifier.clip(CircleShape).background(if (i == 0) Gold else Paper).padding(horizontal = 11.dp, vertical = 6.dp)
                )
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Field).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (mascotEnabled) Mascot(MascotMood.Worried, Modifier.width(34.dp))
        else Icon(Icons.Rounded.Savings, contentDescription = null, tint = Pink, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Food & Dining is at 80%", style = AppType.Label, color = Ink)
            Spacer(Modifier.height(6.dp))
            ProgressBar(0.8f, color = Pink, height = 6.dp)
        }
    }
}

/** The categories setup adds, as chips. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StarterCategories() {
    Spacer(Modifier.height(22.dp))
    Text(
        "We'll add ${DefaultCategories.STARTER.size} starter categories",
        style = AppType.Label, color = Ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(10.dp))
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        DefaultCategories.STARTER.forEach {
            Text("${it.emoji} ${it.name}", style = AppType.Chip, color = InkSoft,
                modifier = Modifier.clip(CircleShape).background(Paper).padding(horizontal = 11.dp, vertical = 6.dp))
        }
    }
    Spacer(Modifier.height(8.dp))
    Text("Edit or delete them any time.", style = AppType.Meta, color = Muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun ColumnScope.SkipAction(text: String, onClick: () -> Unit) {
    TextAction(text, onClick, color = Muted, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp))
}

@Composable
private fun ColumnScope.RestoreAction(busy: Boolean, onClick: () -> Unit) {
    Text(
        if (busy) buildAnnotatedString { append("Restoring…") } else buildAnnotatedString {
            append("Moving from another phone? ")
            withStyle(SpanStyle(color = Gold)) { append("Restore a backup") }
        },
        style = AppType.Action, color = Muted, textAlign = TextAlign.Center,
        modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)
            .clip(FieldShape).clickable(role = Role.Button, onClick = onClick).padding(vertical = 4.dp)
    )
}
