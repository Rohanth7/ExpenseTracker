package com.example.expensetracker.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.expensetracker.data.period.DatePreset
import com.example.expensetracker.data.period.BudgetPeriod
import com.example.expensetracker.ui.theme.AppType
import com.example.expensetracker.ui.theme.Ink
import com.example.expensetracker.ui.theme.Gold
import com.example.expensetracker.ui.theme.Muted

/**
 * One radio row per [DatePreset]; "Choose dates" opens the date-range picker and then shows the
 * dates picked. Closing the picker without dates goes back to the option chosen before, since
 * "Choose dates" needs some. [allLabel] names [DatePreset.ALL].
 */
@Composable
fun DatePresetOptions(
    preset: DatePreset,
    custom: Pair<Long, Long>?,
    pickerTitle: String,
    allLabel: String = DatePreset.ALL.label,
    onChange: (DatePreset, Pair<Long, Long>?) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }
    var beforePicker by remember { mutableStateOf(preset) }
    Column {
        DatePreset.entries.forEach { p ->
            val select = {
                if (p == DatePreset.CUSTOM) { if (preset != DatePreset.CUSTOM) beforePicker = preset; showPicker = true }
                onChange(p, custom)
            }
            Row(Modifier.fillMaxWidth().clickable(onClick = select), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = preset == p, onClick = select,
                    colors = RadioButtonDefaults.colors(selectedColor = Gold, unselectedColor = Muted))
                Text(when {
                    p == DatePreset.ALL -> allLabel
                    p == DatePreset.CUSTOM && custom != null -> BudgetPeriod.dayRangeLabel(custom.first, custom.second)
                    else -> p.label
                }, color = Ink, style = AppType.Body)
            }
        }
    }
    if (showPicker) DateRangePickerDialog(pickerTitle, initial = custom,
        onDismiss = { showPicker = false; if (custom == null) onChange(beforePicker, null) }) {
        showPicker = false
        onChange(DatePreset.CUSTOM, it)
    }
}
