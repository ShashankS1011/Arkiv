package com.example.arkiv.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.arkiv.R
import com.example.arkiv.data.model.ArchiveItemDoc
import com.example.arkiv.databinding.ItemArchiveDocBinding
import com.example.arkiv.utils.DateUtils
import java.util.Locale

class ArchiveAdapter(
    private val onItemClick: (ArchiveItemDoc) -> Unit,
    private val onItemLongClick: (ArchiveItemDoc) -> Unit,
    private val onFavoriteClick: (ArchiveItemDoc) -> Unit,
    private val isFavoriteCheck: (String) -> Boolean,
    private val onShareClick: (ArchiveItemDoc) -> Unit = {}
) : ListAdapter<ArchiveItemDoc, ArchiveAdapter.ArchiveViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArchiveViewHolder {
        val binding = ItemArchiveDocBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ArchiveViewHolder(binding, onItemClick, onItemLongClick, onFavoriteClick, isFavoriteCheck, onShareClick)
    }

    override fun onBindViewHolder(holder: ArchiveViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ArchiveViewHolder(
        private val binding: ItemArchiveDocBinding,
        private val onItemClick: (ArchiveItemDoc) -> Unit,
        private val onItemLongClick: (ArchiveItemDoc) -> Unit,
        private val onFavoriteClick: (ArchiveItemDoc) -> Unit,
        private val isFavoriteCheck: (String) -> Boolean,
        private val onShareClick: (ArchiveItemDoc) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(doc: ArchiveItemDoc) {
            binding.tvTitle.text = doc.title

            val formattedDate = DateUtils.formatItemDate(doc.date ?: doc.year)
            val creatorText = buildString {
                if (!doc.creator.isNullOrBlank()) {
                    append("By ${doc.creator}")
                    if (formattedDate != null) append(" • $formattedDate")
                } else if (formattedDate != null) {
                    append("Date: $formattedDate")
                } else {
                    append("ID: ${doc.identifier}")
                }
            }
            binding.tvCreator.text = creatorText

            if (!doc.mediatype.isNullOrBlank()) {
                binding.chipMediatype.visibility = View.VISIBLE
                binding.chipMediatype.text = doc.mediatype.lowercase(Locale.US)
                val iconRes = getIconForMediatype(doc.mediatype)
                binding.chipMediatype.setChipIconResource(iconRes)
            } else {
                binding.chipMediatype.visibility = View.GONE
            }

            if (doc.downloads > 0) {
                binding.tvDownloads.visibility = View.VISIBLE
                binding.tvDownloads.text = String.format(Locale.US, "%,d", doc.downloads)
            } else {
                binding.tvDownloads.visibility = View.GONE
            }

            val isFav = isFavoriteCheck(doc.identifier)
            if (isFav) {
                binding.btnFavorite.setImageResource(R.drawable.ic_heart)
                binding.btnFavorite.setColorFilter(ContextCompat.getColor(binding.root.context, android.R.color.holo_red_dark))
            } else {
                binding.btnFavorite.setImageResource(R.drawable.ic_heart)
                binding.btnFavorite.clearColorFilter()
            }

            binding.btnShareItem.setOnClickListener {
                onShareClick(doc)
            }

            binding.btnFavorite.setOnClickListener {
                onFavoriteClick(doc)
                val newFavState = isFavoriteCheck(doc.identifier)
                if (newFavState) {
                    binding.btnFavorite.setImageResource(R.drawable.ic_heart)
                    binding.btnFavorite.setColorFilter(ContextCompat.getColor(binding.root.context, android.R.color.holo_red_dark))
                } else {
                    binding.btnFavorite.setImageResource(R.drawable.ic_heart)
                    binding.btnFavorite.clearColorFilter()
                }
            }

            val fallbackIcon = getIconForMediatype(doc.mediatype)

            // Load Internet Archive thumbnail with Coil
            binding.ivThumbnail.load(doc.thumbnailUrl) {
                crossfade(true)
                placeholder(fallbackIcon)
                error(fallbackIcon)
            }

            binding.root.setOnClickListener {
                onItemClick(doc)
            }

            binding.root.setOnLongClickListener {
                onItemLongClick(doc)
                true
            }
        }

        private fun getIconForMediatype(mediatype: String?): Int {
            return when (mediatype?.lowercase(Locale.US)) {
                "texts" -> R.drawable.ic_book
                "movies" -> R.drawable.ic_movie
                "audio" -> R.drawable.ic_audio
                "software" -> R.drawable.ic_software
                else -> R.drawable.ic_archive_logo
            }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<ArchiveItemDoc>() {
        override fun areItemsTheSame(oldItem: ArchiveItemDoc, newItem: ArchiveItemDoc): Boolean {
            return oldItem.identifier == newItem.identifier
        }

        override fun areContentsTheSame(oldItem: ArchiveItemDoc, newItem: ArchiveItemDoc): Boolean {
            return oldItem == newItem
        }
    }
}
