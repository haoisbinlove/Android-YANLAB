package com.yanlab.app.presentation.ai.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yanlab.app.domain.ai.model.ChatMessage
import com.yanlab.app.domain.ai.model.MessageRole
import java.time.format.DateTimeFormatter
import java.time.ZoneId

@Composable
fun ChatBubble(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    val isUser = message.role == MessageRole.USER
    val bubbleAlignment = if (isUser) Alignment.End else Alignment.Start

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        val bubbleShape = RoundedCornerShape(
            topStart = 24.dp,
            topEnd = 24.dp,
            bottomStart = if (isUser) 24.dp else 4.dp,
            bottomEnd = if (isUser) 4.dp else 24.dp
        )

        Surface(
            modifier = Modifier
                .align(bubbleAlignment)
                .widthIn(min = 48.dp, max = 320.dp),
            shape = bubbleShape,
            shadowElevation = 2.dp,
            color = Color.Transparent
        ) {
            Column(
                modifier = Modifier
                    .background(
                        if (isUser) {
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFFFF9AC9),
                                    Color(0xFFFFC4E1)
                                )
                            )
                        } else {
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF6BC8FF),
                                    Color(0xFFC2F1FF)
                                )
                            )
                        },
                        shape = bubbleShape
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (!isUser) {
                    Text(
                        text = "YanYan @ AI Lab",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = Color(0xFF004C7F)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                }
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) Color(0xFF40252C) else Color(0xFF042E45)
                )
                if (message.attachments.isNotEmpty()) {
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "📎 附件 x${message.attachments.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF38566F)
                    )
                }
            }
        }

        Text(
            text = message.createdAt
                .atZone(ZoneId.systemDefault())
                .toLocalTime()
                .format(DateTimeFormatter.ofPattern("HH:mm")),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier
                .align(bubbleAlignment),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = if (isUser) TextAlign.End else TextAlign.Start
        )
    }
}
