package com.cigarette.recorder.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.cigarette.recorder.R
import com.cigarette.recorder.data.CigaretteRecord
import com.cigarette.recorder.ui.theme.Accent
import com.cigarette.recorder.ui.theme.DialogBackground
import com.cigarette.recorder.ui.theme.GrayMedium
import com.cigarette.recorder.ui.theme.Secondary

@Composable
fun RecordItemWithContextMenu(
    record: CigaretteRecord,
    onEdit: (CigaretteRecord) -> Unit,
    onDelete: (CigaretteRecord) -> Unit
) {
    var menuExpanded by remember(record.id) { mutableStateOf(false) }

    Box {
        RecordItem(
            record = record,
            modifier = Modifier.pointerInput(record.id) {
                detectTapGestures(
                    onLongPress = { menuExpanded = true }
                )
            }
        )
        if (menuExpanded) {
            Popup(
                alignment = Alignment.TopStart,
                offset = IntOffset.Zero,
                onDismissRequest = { menuExpanded = false },
                properties = PopupProperties(
                    focusable = true,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true
                )
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = DialogBackground,
                    tonalElevation = 1.dp,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, GrayMedium)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.menu_edit),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    menuExpanded = false
                                    onEdit(record)
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            color = Secondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .height(14.dp)
                                .width(1.dp)
                                .background(GrayMedium)
                        )
                        Text(
                            text = stringResource(R.string.menu_delete),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    menuExpanded = false
                                    onDelete(record)
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            color = Accent,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}
