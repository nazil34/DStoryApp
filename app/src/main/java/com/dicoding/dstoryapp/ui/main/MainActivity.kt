package com.dicoding.dstoryapp.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.dicoding.dstoryapp.data.Result
import com.dicoding.dstoryapp.databinding.ActivityMainBinding
import com.dicoding.dstoryapp.ui.addStory.AddStoryActivity
import com.dicoding.dstoryapp.ui.detailStory.DetailStoryActivity
import com.dicoding.dstoryapp.ui.welcome.WellcomeActivity
import com.dicoding.dstoryapp.utils.StoryAdapter
import com.dicoding.dstoryapp.utils.StoryViewModel
import com.dicoding.dstoryapp.utils.ViewModelFactory

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val storyViewModel: StoryViewModel by viewModels {
        ViewModelFactory.getInstance(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()
        binding.rvStory.layoutManager = LinearLayoutManager(this)

        storyViewModel.session.observe(this) { session ->
            if (!session) {
                startActivity(Intent(this, WellcomeActivity::class.java))
                finish()
            }
        }

        observeStories()
        setupActions()

        storyViewModel.toastMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeStories() {
        storyViewModel.getListStoryByToken().observe(this) { result ->
            when (result) {
                is Result.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                }
                is Result.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.rvStory.adapter = StoryAdapter(result.data) { story ->
                        val intent = Intent(this, DetailStoryActivity::class.java).apply {
                            putExtra(DetailStoryActivity.EXTRA_DETAIL, story)
                        }
                        startActivity(intent)
                    }
                }
                is Result.Error -> {
                    binding.progressBar.visibility = View.GONE
                }
            }
        }
    }

    private fun setupActions() {
        binding.btnAddStory.setOnClickListener {
            val intent = Intent(this@MainActivity, AddStoryActivity::class.java)
            startActivity(intent)
        }

        binding.btnLogout.setOnClickListener {
            storyViewModel.logout()
        }
    }
}