package com.dicoding.dstoryapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.paging.LoadState
import androidx.paging.LoadStateAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dicoding.dstoryapp.databinding.ItemLoadBinding

class LoadingStateAdapter(private val onRetry: () -> Unit): LoadStateAdapter<LoadingStateAdapter.LoadStateViewHolder>() {

    class LoadStateViewHolder(private val itemBinding: ItemLoadBinding, onRetry: () -> Unit) :
        RecyclerView.ViewHolder(itemBinding.root) {
            init {
                itemBinding.btnRetry.setOnClickListener { onRetry() }
            }

            fun bindState(state: LoadState) {
                itemBinding.progressBar.isVisible = state is LoadState.Loading
                itemBinding.btnRetry.isVisible = state is LoadState.Error
                itemBinding.errorMsg.isVisible = state is LoadState.Error
            }
        }

    override fun onBindViewHolder(holder: LoadStateViewHolder, loadState: LoadState) {
        holder.bindState(loadState)
    }

    override fun onCreateViewHolder(parent: ViewGroup, loadState: LoadState): LoadStateViewHolder {
        val itemBinding = ItemLoadBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LoadStateViewHolder(itemBinding, onRetry)
    }
}