package com.dicoding.dstoryapp.utils

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.dicoding.dstoryapp.R
import com.dicoding.dstoryapp.data.local.StoryEntity
import com.dicoding.dstoryapp.databinding.StoryCardBinding

class StoryAdapter(private val story: List<StoryEntity>,
                   private val onItemClick: (StoryEntity) -> Unit
) : RecyclerView.Adapter<StoryAdapter.ListStoryViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListStoryViewHolder {
        val binding = StoryCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ListStoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ListStoryViewHolder, position: Int) {
        val story = story[position]
        holder.bind(story)
    }

    override fun getItemCount(): Int = story.size

    inner class ListStoryViewHolder(private val binding: StoryCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(story: StoryEntity) {
            binding.apply {
                username.text = story.name
                uploadAt.text = story.createdAt

                Glide.with(itemView.context)
                    .load(story.photoUrl)
                    .placeholder(R.drawable.ic_place_holder)
                    .into(mediaCover)


                root.setOnClickListener {
                    onItemClick(story)
                }
            }
        }
    }
}