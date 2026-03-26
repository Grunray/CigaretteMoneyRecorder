package com.cigarette.recorder.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cigarette.recorder.R
import com.cigarette.recorder.data.SmokeCountStats
import com.cigarette.recorder.ui.theme.Accent
import com.cigarette.recorder.ui.theme.Secondary
import com.cigarette.recorder.ui.theme.TextDark
import java.text.DecimalFormat

@Composable
fun SmokingCountStatsCard(stats: SmokeCountStats) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = com.cigarette.recorder.ui.theme.TextLight
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(24.dp)
                    .background(
                        color = Secondary,
                        shape = RoundedCornerShape(2.dp)
                    )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.smoke_stats_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = Secondary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SmokeStatCell(
                        label = stringResource(R.string.smoke_total_times),
                        value = stats.totalTimes.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    SmokeStatCell(
                        label = stringResource(R.string.smoke_day_span),
                        value = stats.daySpan.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    SmokeStatCell(
                        label = stringResource(R.string.smoke_avg_times),
                        value = DecimalFormat("#0.000").format(stats.avgTimes),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SmokeStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextDark,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Accent
        )
    }
}
