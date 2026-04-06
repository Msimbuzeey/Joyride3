package com.example.joyride3.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket

sealed class NetInterfaceState {
    data object Idle : NetInterfaceState()
    data object Listening : NetInterfaceState()
    data class Connected(val clientCount: Int) : NetInterfaceState()
    data object Error : NetInterfaceState()
}


data class NetInterface(
    val address: String,
    val port: Int = 0,
    var status: NetInterfaceState = NetInterfaceState.Idle,
    val clients: List<Socket> = emptyList()
)


class ServerSocketHandler {
    private val _interfaces = MutableStateFlow<List<NetInterface>>(emptyList())
    val interfaces: StateFlow<List<NetInterface>> = _interfaces.asStateFlow()

    private var serverSocket: ServerSocket? = null
    private var connectedClientSocket: Socket? = null

    private val scope = CoroutineScope(Dispatchers.IO)

    /**
     * Method to fetch all local IP addresses accessible from the android phone.
     * Searches all Network Interfaces of the phone, filters off **/
    fun fetchLocalIps() {
        val localAddresses =
            NetworkInterface.getNetworkInterfaces()?.toList()?.flatMap { networkInterface ->
                networkInterface.inetAddresses?.toList()?.filter {
                    !it.isLoopbackAddress && it is Inet4Address
                }?.map {
                    scope.launch {
                        printData(networkInterface, it)
                    }
                    it.hostAddress
                } ?: emptyList()
            } ?: emptyList()

        val updatedInterfaces = mutableListOf<NetInterface>()

        localAddresses.forEach { address ->
            val existingInterface = _interfaces.value.find { it.address == address }
            if (existingInterface != null) {
                updatedInterfaces.add(existingInterface)  // Preserve active servers
            } else {
                updatedInterfaces.add(NetInterface(address))  // Add new address
            }
        }

        _interfaces.value = updatedInterfaces
    }


    private val servers = mutableMapOf<String, ServerSocket>()

    fun startServer(netInterface: NetInterface, port: Int) {
        if (servers.containsKey(netInterface.address)) return

        scope.launch {
            try {
                val serverSocket =
                    ServerSocket(port, 50, InetAddress.getByName(netInterface.address))
                servers[netInterface.address] = serverSocket
                updateNetInterfaces { list ->
                    list.map {
                        if (it.address == netInterface.address) it.copy(
                            port = port,
                            status = NetInterfaceState.Listening
                        )
                        else it
                    }
                }

                while (!serverSocket.isClosed) {
                    val clientSocket = serverSocket.accept()
                    addClient(netInterface.address, clientSocket)
                }
            } catch (e: Exception) {
                updateNetInterfaces { list ->
                    list.map { if (it.address == netInterface.address) it.copy(status = NetInterfaceState.Error) else it }
                }
            }
        }
    }

    private fun addClient(address: String, client: Socket) {
        updateNetInterfaces { list ->
            list.map {
                if (it.address == address) {
                    it.copy(
                        clients = it.clients + client,
                        status = NetInterfaceState.Connected(it.clients.size + 1)
                    )
                } else it
            }
        }
    }

    suspend fun sendMessage(address: String, clientIndex: Int, message: String) {
        withContext(Dispatchers.IO) {
            println("Sending $message to $address")

            val netInterface =
                _interfaces.value.find { it.address == address } ?: return@withContext
            if (clientIndex in netInterface.clients.indices) {
                try {
                    val client = netInterface.clients[clientIndex]
                    client.getOutputStream().apply {
                        write("$message\n".toByteArray())
                        flush()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun stopServer(address: String) {
        servers[address]?.close()
        servers.remove(address)
        updateNetInterfaces { list ->
            list.map {
                if (it.address == address) {
                    it.clients.forEach { client -> client.close() }
                    it.copy(port = 0, clients = emptyList(), status = NetInterfaceState.Idle)
                } else it
            }
        }
    }

    private fun updateNetInterfaces(update: (List<NetInterface>) -> List<NetInterface>) {
        _interfaces.value = update(_interfaces.value)
    }

    fun release() {
        connectedClientSocket?.close()
        serverSocket?.close()
    }

    private suspend fun printData(ni: NetworkInterface, inetAddress: InetAddress) {
        withContext(Dispatchers.IO) {
            println("DispName: ${ni.displayName},Index: ${ni.index}")
            println(" Hostname: ${inetAddress.hostName}\n Can Name: ${inetAddress.canonicalHostName},\n Address: ${inetAddress.address}\n HostAddress: ${inetAddress.hostAddress}")
            println("---------------------------------------------------")
        }
    }
}