package com.example.joyride3

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.joyride3.data.ChatEntry
import com.example.joyride3.data.NetInterface
import com.example.joyride3.data.NetInterfaceState
import com.example.joyride3.data.SenderPerspectives
import com.example.joyride3.data.ServerSocketHandler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(private val socketHandler: ServerSocketHandler) :
    ViewModel() {
    var inputContent by mutableStateOf("")
    var cmdList = mutableStateListOf<ChatEntry>()

    var serverHostIps = socketHandler.interfaces.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        emptyList()
    )

    init {
        reFetchIps()
    }

    fun reFetchIps() {
        socketHandler.fetchLocalIps()
    }

    fun onSubmit() {
        if (inputContent.isNotEmpty()) {
            viewModelScope.launch {
                serverHostIps.value.forEach { netInterface ->
                    netInterface.clients.forEachIndexed { index, _ ->
                        socketHandler.sendMessage(
                            netInterface.address,
                            index,
                            inputContent
                        )
                    }
                }
            }
            cmdList.add(
                ChatEntry(inputContent, getTime(), SenderPerspectives.SENDER_PERSPECTIVE_ME)
            )
            inputContent = ""
        }
    }

    fun toggleInterfaceServer(serverAddress: String) {
        val netInterfaceToStart = findNetInterfaceByAddress(serverAddress) ?: return

        if (netInterfaceToStart.status is NetInterfaceState.Listening) {
            socketHandler.stopServer(address = serverAddress)
        } else {
            socketHandler.startServer(netInterfaceToStart, port = 33455)
        }
    }

    private fun findNetInterfaceByAddress(address: String): NetInterface? {
        return socketHandler.interfaces.value.firstOrNull { it.address == address }
    }

    /*fun sendData(msg:String){
        socketHandler.sendMessage()
    }*/


    private fun getTime(): String {
        val currentTime = LocalTime.now()
        val formatter = DateTimeFormatter.ofPattern("HH:mm")
        return currentTime.format(formatter)
    }

    override fun onCleared() {
        socketHandler.release()
        super.onCleared()
    }
}


/*

try {
    withContext(Dispatchers.IO) {
        serverSocket = chatViewModel.serverHostIp?.let {
            createServerSocket(
                it,
                chatViewModel.serverHostPort
            )
        }!!
//                                Toast.makeText(
//                                    applicationContext,
//                                    "CONNECTED to ${client.inetAddress}",
//                                    Toast.LENGTH_SHORT
//                                ).show()
    }
} catch (ex: Exception) {
    Toast.makeText(
        applicationContext, "Connection Failed", Toast.LENGTH_SHORT
    ).show()
    ex.printStackTrace()

    when (ex) {
        is BindException -> {
            Toast.makeText(
                applicationContext,
                "Can't assign address please turn on hotspot",
                Toast.LENGTH_SHORT
            ).show()
        }

        else -> {}
    }
}
                        finally {
                            withContext(Dispatchers.IO) {
                                client.close()
                                serverSocket.close()
                            }
                        }
*/