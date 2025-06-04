package com.example.airbnbclone.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.airbnbclone.R
import com.example.airbnbclone.databinding.ItemListingBinding
import com.example.airbnbclone.model.Listing

class ListingAdapter(private val onItemClick: (Listing) -> Unit) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var listings = listOf<Listing>()
    private var showLoading = false

    companion object {
        private const val VIEW_TYPE_ITEM = 0
        private const val VIEW_TYPE_LOADING = 1
    }

    // Main listing ViewHolder
    inner class ListingViewHolder(val binding: ItemListingBinding) :
        RecyclerView.ViewHolder(binding.root)

    // Loader ViewHolder (no binding needed)
    inner class LoadingViewHolder(view: View) : RecyclerView.ViewHolder(view)

    override fun getItemViewType(position: Int): Int {
        return if (position < listings.size) VIEW_TYPE_ITEM else VIEW_TYPE_LOADING
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_ITEM) {
            val binding = ItemListingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            ListingViewHolder(binding)
        } else {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_loading, parent, false)
            LoadingViewHolder(view)
        }
    }

    override fun getItemCount(): Int = listings.size + if (showLoading) 1 else 0

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ListingViewHolder) {
            val listing = listings[position]
            holder.binding.name.text = listing.name
            holder.binding.price.text = "Price: \$${listing.price}"
            holder.binding.address.text = listing.address.street

            val imageUrl = listing.images.picture_url

            Glide.with(holder.itemView.context)
                .load(if (!imageUrl.isNullOrEmpty()) imageUrl else R.drawable.placeholder_listing)
                .placeholder(R.drawable.placeholder_listing)
                .error(R.drawable.placeholder_listing)
                .into(holder.binding.imageView)

            holder.itemView.setOnClickListener {
                onItemClick(listing)
            }
        }
        // No binding logic for LoadingViewHolder — it just shows the loader layout
    }

    fun submitList(newListings: List<Listing>) {
        listings = newListings
        notifyDataSetChanged()
    }

    fun appendList(newListings: List<Listing>) {
        val start = listings.size
        listings = listings + newListings
        notifyItemRangeInserted(start, newListings.size)
    }

    fun showLoadingFooter(show: Boolean) {
        if (show == showLoading) return
        showLoading = show
        if (show) {
            notifyItemInserted(listings.size)
        } else {
            notifyItemRemoved(listings.size)
        }
    }
}
