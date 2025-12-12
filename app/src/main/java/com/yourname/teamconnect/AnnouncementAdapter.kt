package com.yourname.teamconnect

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.yourname.teamconnect.data.model.Announcement
import com.yourname.teamconnect.databinding.ItemAnnouncementBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.util.Log

class AnnouncementAdapter(
    private val onItemClicked: (Announcement) -> Unit,
    private val onDeleteClicked: (Announcement) -> Unit,
    private var currentUserId: String?
) : ListAdapter<Announcement, AnnouncementAdapter.AnnouncementViewHolder>(AnnouncementDiffCallback()) {

    fun setCurrentUserId(userId: String?) {
        this.currentUserId = userId
        notifyDataSetChanged()
    }

    inner class AnnouncementViewHolder(
        private val binding: ItemAnnouncementBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(announcement: Announcement) {
            binding.textTitle.text = announcement.title
            binding.textContent.text = announcement.content

            val formattedTime = formatTimestamp(announcement.timestamp?.toDate() ?: Date())
            binding.textAuthorTime.text = "Posted by ${announcement.authorName} | $formattedTime"

            binding.root.setOnClickListener {
                onItemClicked(announcement)
            }

            Log.d("DELETE_CHECK",
                "A ID: ${announcement.authorId} | " +
                        "U ID: $currentUserId | " +
                        "A.Doc ID: ${announcement.id} | " +
                        "Match: ${announcement.authorId == currentUserId}"
            )
            val isAuthor =
                currentUserId != null &&
                        announcement.authorId.isNotEmpty() &&
                        announcement.authorId == currentUserId

            binding.buttonDelete.visibility = if (isAuthor) View.VISIBLE else View.GONE

            if (isAuthor) {
                if (announcement.id.isNotEmpty()) {
                    binding.buttonDelete.setOnClickListener {
                        onDeleteClicked(announcement)
                    }
                }
            } else {
                binding.buttonDelete.setOnClickListener(null)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnnouncementViewHolder {
        val binding = ItemAnnouncementBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AnnouncementViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AnnouncementViewHolder, position: Int) {
        val announcement = getItem(position)
        holder.bind(announcement)
    }

    private fun formatTimestamp(date: Date): String {
        val formatter = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
        return formatter.format(date)
    }
}

class AnnouncementDiffCallback : DiffUtil.ItemCallback<Announcement>() {
    override fun areItemsTheSame(oldItem: Announcement, newItem: Announcement): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Announcement, newItem: Announcement): Boolean {
        return oldItem == newItem
    }
}