package com.isfa.sistempemasarankerajinankulituser.ui.chat

import com.isfa.sistempemasarankerajinankulituser.data.response.MessagesItemGetChat

sealed class ChatItem {
    data class Message(val message: MessagesItemGetChat) : ChatItem()
    data class DateHeader(val date: String) : ChatItem()
}