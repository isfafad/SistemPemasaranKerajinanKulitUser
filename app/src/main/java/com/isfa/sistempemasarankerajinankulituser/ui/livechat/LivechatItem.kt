package com.isfa.sistempemasarankerajinankulituser.ui.livechat

import com.isfa.sistempemasarankerajinankulituser.data.response.MessagesItemLivechat

sealed class LivechatItem {
    data class Message(val message: MessagesItemLivechat) : LivechatItem()
    data class DateHeader(val date: String) : LivechatItem()
}