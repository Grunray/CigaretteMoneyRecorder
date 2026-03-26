package com.cigarette.recorder.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cigarette.recorder.ui.theme.Accent
import com.cigarette.recorder.ui.theme.AccentGradientEnd
import com.cigarette.recorder.ui.theme.TextLight

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AddRecordButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val clickModifier = Modifier
            .size(64.dp)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape
            )
            .clip(CircleShape)
            .then(
                if (onLongClick != null) {
                    Modifier.combinedClickable(
                        onClick = onClick,
                        onLongClick = onLongClick,
                        role = Role.Button
                    )
                } else {
                    Modifier.clickable(
                        role = Role.Button,
                        onClick = onClick
                    )
                }
            )
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Accent, AccentGradientEnd)
                ),
                shape = CircleShape
            )

        Box(
            modifier = clickModifier,
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "+",
                fontSize = 32.sp,
                color = TextLight
            )
        }
    }
}
