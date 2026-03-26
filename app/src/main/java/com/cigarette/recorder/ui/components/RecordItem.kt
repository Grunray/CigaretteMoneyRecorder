package com.cigarette.recorder.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cigarette.recorder.R
import com.cigarette.recorder.data.CigaretteRecord
import com.cigarette.recorder.ui.theme.Accent
import com.cigarette.recorder.ui.theme.Secondary
import com.cigarette.recorder.ui.theme.TextDark
import com.cigarette.recorder.util.DateUtils
import java.text.DecimalFormat

@Composable
fun RecordItem(
    record: CigaretteRecord,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = com.cigarette.recorder.ui.theme.TextLight
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = record.cigaretteName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = TextDark
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = DateUtils.formatDateTime(record.date),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF999999)
                    )
                    Text(
                        text = stringResource(R.string.count_label, record.quantity),
                        style = MaterialTheme.typography.bodySmall,
                        color = Secondary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Column(
                modifier = Modifier.padding(start = 16.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "¥${DecimalFormat("#0").format(record.totalPrice)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Accent
                )
                Text(
                    text = stringResource(R.string.unit_price, DecimalFormat("#0").format(record.unitPrice)),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF666666)
                )
            }
        }
    }
}

