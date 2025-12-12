package com.yourname.teamconnect.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.yourname.teamconnect.data.model.Announcement
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

private const val ANNOUNCEMENTS_COLLECTION = "announcements"

class AnnouncementRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {

    fun getAnnouncements(): Flow<List<Announcement>> = callbackFlow {
        val query = firestore.collection(ANNOUNCEMENTS_COLLECTION)
            .orderBy("timestamp", Query.Direction.DESCENDING)

        val subscription = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            val announcements = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(Announcement::class.java)
            } ?: emptyList()

            trySend(announcements).isSuccess
        }

        awaitClose { subscription.remove() }
    }
    suspend fun createAnnouncement(title: String, content: String) {
        val user = auth.currentUser ?: throw IllegalStateException("User not authenticated.")

        val newAnnouncement = Announcement(
            title = title,
            content = content,
            authorId = user.uid,
            authorName = user.email ?: "Team Member"
        )

        firestore.collection(ANNOUNCEMENTS_COLLECTION)
            .add(newAnnouncement)
            .await()
    }
    suspend fun updateAnnouncement(announcementId: String, newTitle: String, newContent: String) {
        val updates = mapOf(
            "title" to newTitle,
            "content" to newContent
        )

        firestore.collection(ANNOUNCEMENTS_COLLECTION)
            .document(announcementId)
            .update(updates)
            .await()
    }

    /**
     * D - Delete Operation
     * Removes an announcement from the database.
     */
    suspend fun deleteAnnouncement(announcementId: String) {
        firestore.collection(ANNOUNCEMENTS_COLLECTION)
            .document(announcementId)
            .delete()
            .await()
    }
}