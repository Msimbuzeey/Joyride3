package com.example.joyride3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.joyride3.ui.screens.ConversationScreen
import com.example.joyride3.ui.theme.Joyride3Theme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            Joyride3Theme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
//                    ChatScreen()
                    val chatViewModel: ChatViewModel = hiltViewModel()
                    ConversationScreen(
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        chatViewModel = chatViewModel,
                    )
                }
            }
        }
    }


}


/*
@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    Joyride3Theme {
        Greeting("Android")
    }
}*/
