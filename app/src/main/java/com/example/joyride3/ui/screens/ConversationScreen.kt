package com.example.joyride3.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.joyride3.ChatViewModel
import com.example.joyride3.R
import com.example.joyride3.data.NetInterface
import com.example.joyride3.ui.components.ChatBubble
import com.example.joyride3.ui.components.NetAddressItem


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
    modifier: Modifier = Modifier,
    chatViewModel: ChatViewModel,
) {
    var isDialogOpen by rememberSaveable { mutableStateOf(false) }

    val state by chatViewModel.serverHostIps.collectAsStateWithLifecycle()

    Box(modifier) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(text = "Sockets", style = MaterialTheme.typography.headlineMedium)
                            /*AnimatedVisibility(visible = chatViewModel.isConnected) {
                                Text(
                                    text = "• Connected",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }*/
                        }
                    },
                    actions = {
                        IconButton(onClick = { isDialogOpen = true }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_cell_tower),
                                contentDescription = "Available Host Addresses"
                            )
                        }
                    },
                    scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
                )
            },
            contentWindowInsets = ScaffoldDefaults
                .contentWindowInsets
                .exclude(WindowInsets.navigationBars)
                .exclude(WindowInsets.ime),
        ) { it ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .weight(.1f)
                        .fillMaxSize()
                ) {
                    items(chatViewModel.cmdList) {
                        ChatBubble(it)
                    }
                }

                OutlinedTextField(
                    value = chatViewModel.inputContent,
                    onValueChange = {
                        chatViewModel.inputContent = it
                    },
                    maxLines = 3,
                    leadingIcon = {
                        IconButton(onClick = { /*TODO*/ }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Shortcut Actions"
                            )
                        }
                    },
                    trailingIcon = {
                        IconButton(onClick = {
                            chatViewModel.onSubmit()
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Send,
                                contentDescription = "Input command",
                            )
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .imePadding() // Moves TextField up when keyboard appears
                        .navigationBarsPadding() // Avoids overlap with system nav bar
                        .fillMaxWidth()
                        .animateContentSize(tween(200))
                )
            }
        }

        if (isDialogOpen) {
            NetworksDialog(
                addressesList = state,
                onDismissRequest = { isDialogOpen = false },
                onRefreshList = { chatViewModel.reFetchIps() },
                onClick = { chatViewModel.toggleInterfaceServer(it) },
            )
        }

    }
}


@Composable
fun NetworksDialog(
    addressesList: List<NetInterface>,
    onDismissRequest: () -> Unit,
    onRefreshList: () -> Unit,
    onClick: (String) -> Unit,
) {
    LaunchedEffect(true) {
        onRefreshList()
    }
    Dialog(
        onDismissRequest = onDismissRequest,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Available Host Addresses",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(
                    onClick = onRefreshList
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_refresh),
                        contentDescription = "Refresh addresses list"
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp)
            )
            if (addressesList.isEmpty()) {
                Text(
                    text = "No Available Ip Addresses, \nTurn on Mobile Data or host a WiFi connection to get Ip addresses",
                    textAlign = TextAlign.Center
                )
            } else {
                LazyColumn {
                    items(addressesList) { netInterface ->
                        NetAddressItem(
                            modifier = Modifier.fillMaxWidth(),
                            netInterface = netInterface,
                            onClick = { onClick(netInterface.address) },
                        )
                    }
                }
            }
        }
    }

}
