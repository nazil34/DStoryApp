package com.dicoding.dstoryapp.adapter

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.app.ActivityOptionsCompat
import androidx.core.util.Pair
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dicoding.dstoryapp.R
import com.dicoding.dstoryapp.data.remote.response.ListStory
import com.dicoding.dstoryapp.databinding.StoryCardBinding
import com.dicoding.dstoryapp.ui.detailStory.DetailStoryActivity

class StoryAdapter: PagingDataAdapter<ListStory, StoryAdapter.ListViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListViewHolder {
        val binding = StoryCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ListViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ListViewHolder, position: Int) {
        val story = getItem(position)
        if (story != null) {
            holder.bind(story)
        }
    }

    class ListViewHolder(private val binding: StoryCardBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ListStory) {
            binding.apply{
                Glide.with(itemView.context)
                    .load(item.photoUrl)
                    .placeholder(R.drawable.ic_place_holder)
                    .into(mediaCover)
                username.text = item.name
                desc.text = item.description
                itemView.setOnClickListener {
                    val intent = Intent(itemView.context, DetailStoryActivity::class.java)
                    val optionsCompat: ActivityOptionsCompat =
                        ActivityOptionsCompat.makeSceneTransitionAnimation(
                            itemView.context as Activity,
                            Pair(mediaCover, "image"),
                            Pair(username, "name"),
                            Pair(desc, "description"),
                        )
                    intent.putExtra(DetailStoryActivity.EXTRA_DETAIL, item)
                    itemView.context.startActivity(intent, optionsCompat.toBundle())
                }
            }
        }
    }

    companion object {
        val DIFF_CALLBACK: DiffUtil.ItemCallback<ListStory> =
            object : DiffUtil.ItemCallback<ListStory>() {
                override fun areItemsTheSame(oldStory: ListStory, newStory: ListStory): Boolean {
                    return oldStory.name == newStory.name
                }

                @SuppressLint("DiffUtilEquals")
                override fun areContentsTheSame(oldStory: ListStory, newStory: ListStory): Boolean {
                    return oldStory == newStory
                }
            }
    }
}