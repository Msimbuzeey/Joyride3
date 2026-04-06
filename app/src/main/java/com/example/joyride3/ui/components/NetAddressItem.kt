package com.example.joyride3.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedIconToggleButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.joyride3.R
import com.example.joyride3.data.NetInterface
import com.example.joyride3.data.NetInterfaceState

@Composable
fun NetAddressItem(
    modifier: Modifier,
    netInterface: NetInterface,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier.padding(start = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = netInterface.address)

        BadgedBox(badge = { if (netInterface.clients.isNotEmpty()) Badge { Text("${netInterface.clients.size}") } }) {
            OutlinedIconToggleButton(
                checked = netInterface.status == NetInterfaceState.Listening,
                onCheckedChange = { onClick() },
                colors = IconButtonDefaults.outlinedIconToggleButtonColors(checkedContainerColor = Color.Green)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_power_settings),
                    contentDescription = "Start Server on ${netInterface.address}",
                )
            }
            /*IconButton(onClick = { onClick() }*//*, modifier = Modifier.background(Color.Green)*//*) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_power_settings),
                    contentDescription = "Start Server on ${netInterface.address}",
                    tint = if (netInterface.status == NetInterfaceState.Listening) Color.Green else LocalContentColor.current
                )
            }*/
        }
    }
}