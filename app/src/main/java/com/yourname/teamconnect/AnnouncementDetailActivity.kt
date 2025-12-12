package com.yourname.teamconnect

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.yourname.teamconnect.databinding.ActivityAnnouncementDetailBinding
import com.yourname.teamconnect.viewmodel.AnnouncementViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.util.Log

@AndroidEntryPoint
class AnnouncementDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnnouncementDetailBinding
    private val viewModel: AnnouncementViewModel by viewModels()

    private var toolbarTitleView: TextView? = null

    private var detailMenu: Menu? = null

    private lateinit var announcementId: String
    private lateinit var authorId: String
    private var isAuthor = false
    private var isEditing = false

    companion object {
        const val EXTRA_ANNOUNCEMENT_ID = "EXTRA_ANNOUNCEMENT_ID"
        const val EXTRA_ANNOUNCEMENT_AUTHOR_ID = "EXTRA_ANNOUNCEMENT_AUTHOR_ID"
        const val EXTRA_TITLE = "EXTRA_ANNOUNCEMENT_TITLE"
        const val EXTRA_CONTENT = "EXTRA_ANNOUNCEMENT_CONTENT"
        const val EXTRA_AUTHOR = "EXTRA_ANNOUNCEMENT_AUTHOR"
        const val EXTRA_TIMESTAMP = "EXTRA_ANNOUNCEMENT_TIMESTAMP"
        private const val TAG = "AnnouncementDetail"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnnouncementDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val toolbar = binding.toolbarDetail
        setSupportActionBar(toolbar)
        toolbarTitleView = toolbar.findViewById(R.id.toolbar_title)
        toolbarTitleView?.text = getString(R.string.view_announcement)

        supportActionBar?.setDisplayShowTitleEnabled(false)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        announcementId = intent.getStringExtra(EXTRA_ANNOUNCEMENT_ID) ?: run {
            Toast.makeText(this, getString(R.string.error_id_missing), Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        authorId = intent.getStringExtra(EXTRA_ANNOUNCEMENT_AUTHOR_ID) ?: ""

        Log.d(TAG, "Retrieved authorId: $authorId")

        val title = intent.getStringExtra(EXTRA_TITLE) ?: ""
        val content = intent.getStringExtra(EXTRA_CONTENT) ?: ""
        val author = intent.getStringExtra(EXTRA_AUTHOR) ?: getString(R.string.unknown_author)
        val timestampLong = intent.getLongExtra(EXTRA_TIMESTAMP, 0L)

        val formattedTime = if (timestampLong > 0) formatTimestamp(Date(timestampLong)) else getString(R.string.time_not_available)

        binding.textDetailAuthorTime.text = getString(R.string.announcement_posted_by, author, formattedTime)

        binding.editTitle.setText(title)
        binding.editContent.setText(content)

        observeUserAndSetupEditing()

        observeStatus()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_announcement_detail, menu)

        this.detailMenu = menu

        updateMenuVisibility()

        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_edit -> {
                toggleEditMode(true)
                true
            }
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun updateMenuVisibility() {
        runOnUiThread {
            val visible = isAuthor && !isEditing
            detailMenu?.findItem(R.id.action_edit)?.isVisible = visible

            Log.d(TAG, "Menu Visibility Updated. isAuthor: $isAuthor, Icon Visible: $visible")
        }
    }
    private fun observeUserAndSetupEditing() {
        lifecycleScope.launch {
            viewModel.currentUserId.collect { currentUserId ->
                val safeCurrentUserId = currentUserId ?: ""

                isAuthor = safeCurrentUserId == authorId

                Log.d(TAG, "Auth Status Collected. Current UID: $safeCurrentUserId | Match: $isAuthor")

                updateMenuVisibility()
            }
        }
    }

    private fun observeStatus() {
        lifecycleScope.launch {
            viewModel.operationStatus.collect { status ->
                status?.let {
                    Toast.makeText(this@AnnouncementDetailActivity, it, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun toggleEditMode(enable: Boolean) {
        isEditing = enable
        binding.editTitle.isEnabled = enable
        binding.editContent.isEnabled = enable

        binding.buttonSave.visibility = if (enable) View.VISIBLE else View.GONE

        val newTitle = if (enable) getString(R.string.edit_announcement) else getString(R.string.view_announcement)
        toolbarTitleView?.text = newTitle
        updateMenuVisibility()

        if (enable) {
            binding.buttonSave.setOnClickListener {
                attemptUpdate()
            }
        }
    }

    private fun attemptUpdate() {
        val newTitle = binding.editTitle.text.toString().trim()
        val newContent = binding.editContent.text.toString().trim()

        if (newTitle.isEmpty() || newContent.isEmpty()) {
            Toast.makeText(this, getString(R.string.title_cannot_be_empty), Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.updateAnnouncement(announcementId, newTitle, newContent)

        toggleEditMode(false)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun formatTimestamp(date: Date): String {
        val formatter = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
        return formatter.format(date)
    }
}