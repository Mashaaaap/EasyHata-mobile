package com.example.easyhata.ui.favorites

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.easyhata.R
import com.example.easyhata.data.model.Listing
import com.example.easyhata.databinding.ListingItemBinding

class FavoritesAdapter(
    private val onClick: (Listing) -> Unit
) : ListAdapter<Listing, FavoritesAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ListingItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ListingItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(listing: Listing) {
            binding.tvAddress.text = buildString {
                append(listing.street ?: "")
                if (!listing.city.isNullOrEmpty()) append(", ${listing.city}")
            }
            binding.tvType.text = listing.type ?: ""
            binding.tvPrice.text = "${listing.price} ${listing.currency ?: "USD"}"
            binding.tvRooms.text = "🛏 ${listing.countOfBedrooms ?: 0}"
            binding.tvBaths.text = "🚿 ${listing.countOfBathrooms ?: 0}"
            binding.tvArea.text = "📐 ${listing.areaSize} м²"

            Glide.with(binding.root)
                .load(listing.images?.firstOrNull())
                .placeholder(R.drawable.ic_launcher_background)
                .into(binding.ivPhoto)

            binding.root.setOnClickListener { onClick(listing) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Listing>() {
        override fun areItemsTheSame(oldItem: Listing, newItem: Listing) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Listing, newItem: Listing) = oldItem == newItem
    }
}