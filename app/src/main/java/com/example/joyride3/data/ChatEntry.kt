package com.example.joyride3.data

data class ChatEntry(
    val body: String,
    val timestamp: String,
    val sender: SenderPerspectives
)

enum class SenderPerspectives{
    SENDER_PERSPECTIVE_ME,
    SENDER_PERSPECTIVE_OTHER
}