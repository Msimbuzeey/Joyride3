package com.example.joyride3.ui.components


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.joyride3.data.ChatEntry
import com.example.joyride3.data.SenderPerspectives

@Composable
fun ChatBubble(entry: ChatEntry) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    var isExpanded by remember {
        mutableStateOf(false)
    }
//
//    LaunchedEffect(key1 = text){
//        isAppeared = true
//    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        contentAlignment = if (entry.sender == SenderPerspectives.SENDER_PERSPECTIVE_ME) Alignment.CenterEnd else Alignment.CenterStart
    ) {
//        AnimatedVisibility(
//            visible = isAppeared,
//            enter = fadeIn(animationSpec = tween(1000)),
//            exit = fadeOut(animationSpec = tween(500))
//        )

        Column(
            modifier = Modifier
                .wrapContentWidth()
                .then(Modifier.widthIn(min = screenWidth * .2f, max = screenWidth * .8f))
                /*.border(
                    2.dp, Color.Blue,
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 0.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    )
                )*/
                .background(
                    color = if (entry.sender == SenderPerspectives.SENDER_PERSPECTIVE_ME) Color.Blue else Color(
                        24,
                        114,
                        248,
                        255
                    ),
                    shape = RoundedCornerShape(20.dp)/*if (entry.sender == SenderPerspectives.SENDER_PERSPECTIVE_ME) RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 0.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    )
                    else RoundedCornerShape(
                        topStart = 0.dp,
                        topEnd = 20.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    )*/
                )
                .clickable {
                    isExpanded = !isExpanded
                }
                .padding(12.dp),
        ) {
            SelectionContainer {
                Text(
                    text = entry.body,
                    color = Color.White, style = MaterialTheme.typography.bodyLarge
                )
            }
            Spacer(modifier = Modifier.height(2.dp))

            AnimatedVisibility(visible = isExpanded) {
                Text(
                    text = entry.timestamp, style = MaterialTheme.typography.labelSmall,
                    color = Color.White, fontWeight = FontWeight.Light
                )
            }
        }
    }
}