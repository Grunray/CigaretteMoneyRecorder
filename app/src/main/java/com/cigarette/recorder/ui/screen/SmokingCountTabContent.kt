package com.cigarette.recorder.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cigarette.recorder.R
import com.cigarette.recorder.ui.components.SmokingCountFilterSection
import com.cigarette.recorder.ui.components.SmokingCountItem
import com.cigarette.recorder.ui.components.SmokingCountStatsCard
import com.cigarette.recorder.ui.theme.Secondary
import com.cigarette.recorder.ui.viewmodel.RecordViewModel

@Composable
fun SmokingCountTabContent(
    viewModel: RecordViewModel,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.smokeCountStats.collectAsState()
    val entries by viewModel.smokingCountEntries.collectAsState()

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            SmokingCountStatsCard(stats = stats)
        }
        item {
            SmokingCountFilterSection(viewModel = viewModel)
        }
        item {
            Text(
                text = stringResource(R.string.recent_smoke_records),
                style = MaterialTheme.typography.titleMedium,
                color = Secondary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        items(entries, key = { it.id }) { entry ->
            SmokingCountItem(
                entry = entry,
                onDelete = { viewModel.deleteSmokingCount(entry) }
            )
        }
    }
}
