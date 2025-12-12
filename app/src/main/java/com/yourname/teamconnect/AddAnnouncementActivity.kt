package com.yourname.teamconnect

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.yourname.teamconnect.databinding.ActivityAddAnnouncementBinding
import com.yourname.teamconnect.viewmodel.AnnouncementViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AddAnnouncementActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAddAnnouncementBinding

    private val viewModel: AnnouncementViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddAnnouncementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Post New Announcement"

        setupSaveButton()
        observeStatus()
    }

    private fun setupSaveButton() {
        binding.buttonSave.setOnClickListener {
            saveAnnouncement()
        }
    }

    private fun observeStatus() {
        lifecycleScope.launch {
            viewModel.operationStatus.collect { status ->
                status?.let {
                    if (it.contains("successfully") || it.contains("posted")) {
                        Toast.makeText(this@AddAnnouncementActivity, it, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    if (it.contains("Error")) {
                        Toast.makeText(this@AddAnnouncementActivity, it, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun saveAnnouncement() {
        val title = binding.editTitle.text.toString().trim()
        val content = binding.editContent.text.toString().trim()

        if (title.isEmpty()) {
            binding.tilTitle.error = "Title cannot be empty"
            return
        } else {
            binding.tilTitle.error = null
        }

        if (content.isEmpty()) {
            binding.tilContent.error = "Content cannot be empty"
            return
        } else {
            binding.tilContent.error = null
        }

        viewModel.createAnnouncement(title, content)


    }
}