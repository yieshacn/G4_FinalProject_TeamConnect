package com.yourname.teamconnect.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.DocumentId

data class Announcement(

    @DocumentId
    var id: String = "",


    val title: String = "",
    val content: String = "",


    val authorId: String = "",
    val authorName: String = "",
    val timestamp: Timestamp = Timestamp.now()
) {
    fun getDisplayTime(): String {
        return timestamp.toDate().toString()
    }
}