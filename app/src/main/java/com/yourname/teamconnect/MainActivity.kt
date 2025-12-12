package com.yourname.teamconnect

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.yourname.teamconnect.databinding.ActivityMainBinding
import com.yourname.teamconnect.viewmodel.AnnouncementViewModel
import com.yourname.teamconnect.data.model.Announcement
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import androidx.appcompat.app.AlertDialog

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: AnnouncementViewModel by viewModels()
    private lateinit var binding: ActivityMainBinding
    private lateinit var announcementAdapter: AnnouncementAdapter
    private var currentUserId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeAnnouncements()
        observeStatus()
        observeCurrentUser()

        binding.fabAddAnnouncement.setOnClickListener {
            val intent = Intent(this, AddAnnouncementActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        announcementAdapter = AnnouncementAdapter(
            onItemClicked = { announcement ->
                navigateToAnnouncementDetail(announcement)
            },
            onDeleteClicked = { announcement ->
                showDeleteConfirmationDialog(announcement)
            },
            currentUserId = currentUserId
        )

        binding.recyclerViewAnnouncements.apply {
            adapter = announcementAdapter
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
    }

    private fun navigateToAnnouncementDetail(announcement: Announcement) {
        val intent = Intent(this, AnnouncementDetailActivity::class.java).apply {
            putExtra(AnnouncementDetailActivity.EXTRA_ANNOUNCEMENT_ID, announcement.id)
            putExtra(AnnouncementDetailActivity.EXTRA_ANNOUNCEMENT_AUTHOR_ID, announcement.authorId)

            putExtra(AnnouncementDetailActivity.EXTRA_TITLE, announcement.title)
            putExtra(AnnouncementDetailActivity.EXTRA_CONTENT, announcement.content)
            putExtra(AnnouncementDetailActivity.EXTRA_AUTHOR, announcement.authorName)
            putExtra(AnnouncementDetailActivity.EXTRA_TIMESTAMP, announcement.timestamp?.toDate()?.time ?: 0L)
        }
        startActivity(intent)
    }
    private fun observeCurrentUser() {
        lifecycleScope.launch {
            viewModel.currentUserId.collect { userId ->
                currentUserId = userId
                announcementAdapter.setCurrentUserId(userId)

                if (userId != null) {
                    Toast.makeText(this@MainActivity, "Signed in anonymously. User ID: ${userId.take(8)}...", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showDeleteConfirmationDialog(announcement: Announcement) {
        AlertDialog.Builder(this)
            .setTitle("Delete Announcement")
            .setMessage("Are you sure you want to permanently delete the announcement titled \"${announcement.title}\"? This action cannot be undone.")
            .setPositiveButton("Delete") { dialog, _ ->
                viewModel.deleteAnnouncement(announcement.id)
                Toast.makeText(this, "Deleting Announcement: ${announcement.title}", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.cancel()
            }
            .show()
    }

    private fun observeAnnouncements() {
        lifecycleScope.launch {
            viewModel.announcements.collect { announcementsList ->
                announcementAdapter.submitList(announcementsList)
            }
        }
    }

    private fun observeStatus() {
        lifecycleScope.launch {
            viewModel.operationStatus.collect { status ->
                status?.let {
                    Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}