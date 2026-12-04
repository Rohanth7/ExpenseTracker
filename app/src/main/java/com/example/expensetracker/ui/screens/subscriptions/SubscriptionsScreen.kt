package com.example.expensetracker.ui.screens.subscriptions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.expensetracker.data.subscriptions.Subscription
import com.example.expensetracker.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.example.expensetracker.ui.components.*
import com.example.expensetracker.ui.util.rupees
import kotlin.math.roundToLong

internal fun formatShortDate(millis: Long): String = SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(millis))

@Composable
fun SubscriptionsScreen(viewModel: SubscriptionsViewModel, onBack: () -> Unit) {
    val subs by viewModel.subscriptions.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.message) {
        val msg = viewModel.message ?: return@LaunchedEffect
        val canUndo = viewModel.lastDismissed != null
        val result = snackbar.showSnackbar(msg, actionLabel = if (canUndo) "Undo" else null,
            duration = if (canUndo) SnackbarDuration.Long else SnackbarDuration.Short)
        if (result == SnackbarResult.ActionPerformed) viewModel.undoDismiss()
        viewModel.clearMessage()
    }

    Scaffold(containerColor = Canvas, contentWindowInsets = NoInsets, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = ScreenPadding, end = ScreenPadding, bottom = 24.dp)
        ) {
            item { ScreenHeader("Subscriptions", onBack = onBack) }
            val list = subs
            when {
                list == null -> Unit
                list.isEmpty() -> item {
                    EmptyState(
                        "No subscriptions found yet",
                        "Thriftpot looks for the same payee charging a similar amount every week, month, 3 months or year. " +
                            "A monthly subscription shows up after 3 payments."
                    )
                }
                else -> {
                    item { Summary(list) }
                    items(list, key = { it.key }) { s ->
                        SubscriptionCard(
                            s,
                            canTrack = viewModel.canTrackAsBill(s),
                            onTrack = { viewModel.trackAsBill(s) },
                            onDismiss = { viewModel.dismiss(s) }
                        )
                    }
                    item {
                        Text(
                            "Found from your payment history: the same payee charging a similar amount at regular intervals. " +
                                "Bills you already track aren't listed.",
                            style = AppType.Meta, color = Muted, modifier = Modifier.padding(top = 14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Summary(list: List<Subscription>) {
    val yearly = list.sumOf { it.yearlyCost }
    MCard {
        Row(verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Text("Estimated cost", style = AppType.Label, color = Muted)
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = Ink)) { append(rupees((yearly / 12).roundToLong().toDouble())) }
                        withStyle(SpanStyle(fontWeight = FontWeight.Medium, color = Muted)) { append(" a month") }
                    },
                    style = AppType.Amount
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("a year", style = AppType.Label, color = Muted)
                Text(rupees(yearly.roundToLong().toDouble()), style = AppType.Amount, color = Ink)
            }
        }
    }
}

@Composable
private fun SubscriptionCard(s: Subscription, canTrack: Boolean, onTrack: () -> Unit, onDismiss: () -> Unit) {
    MCard(Modifier.padding(top = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(s.name, style = AppType.Item, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(end = 8.dp))
            Text(rupees(s.amount), style = AppType.Amount, color = Ink)
        }
        Text("${s.cadence.label} · next around ${formatShortDate(s.nextExpected)}", style = AppType.Meta, color = Muted)
        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (canTrack) Chip("Remind me", selected = false, onClick = onTrack)
            Chip("Not a subscription", selected = false, onClick = onDismiss)
        }
    }
}
