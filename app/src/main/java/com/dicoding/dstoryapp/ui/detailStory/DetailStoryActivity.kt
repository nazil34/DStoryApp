package com.dicoding.dstoryapp.ui.detailStory

import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.MenuItem
import android.widget.TextView
import androidx.appcompat.app.ActionBar
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.dicoding.dstoryapp.R
import com.dicoding.dstoryapp.data.local.StoryEntity
import com.dicoding.dstoryapp.databinding.ActivityDetailStoryBinding

class DetailStoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailStoryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.progressBar.visibility = android.view.View.VISIBLE

        setActionBar()
        val story = intent.getParcelableExtra<StoryEntity>(EXTRA_DETAIL)
        story?.let {
            binding.progressBar.visibility = android.view.View.GONE
            binding.username.text = it.name
            binding.uploadAt.text = it.createdAt
            binding.desc.text = it.description
            Glide.with(this)
                .load(it.photoUrl)
                .placeholder(R.drawable.ic_place_holder)
                .into(binding.imageStory)
        }
    }

    companion object {
        const val EXTRA_DETAIL = "extra_detail"
    }

    private fun setActionBar() {
        supportActionBar?.setBackgroundDrawable(ContextCompat.getDrawable(this, R.drawable.white_bg_action_bar))
        supportActionBar?.elevation = 0f
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayShowCustomEnabled(true)
        supportActionBar?.apply {
            val textView = TextView(this@DetailStoryActivity).apply {
                text = context.getString(R.string.kembali)
                textSize = 16f
                setTypeface(typeface, Typeface.NORMAL)
                setTextColor(ContextCompat.getColor(context, R.color.black))
                setBackgroundColor(ContextCompat.getColor(context, R.color.white))
                gravity = Gravity.START
            }
            setCustomView(
                textView,
                ActionBar.LayoutParams(
                    ActionBar.LayoutParams.MATCH_PARENT,
                    ActionBar.LayoutParams.WRAP_CONTENT,
                    Gravity.START
                )

            )
        }
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}