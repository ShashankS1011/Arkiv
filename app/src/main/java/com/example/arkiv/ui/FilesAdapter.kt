package com.example.arkiv.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.arkiv.R
import com.example.arkiv.data.model.FileMetadata
import com.example.arkiv.databinding.ItemFileBinding
import java.util.Locale

class FilesAdapter(
    private val onDownloadClick: (FileMetadata) -> Unit,
    private val onFileLongClick: (FileMetadata) -> Unit,
    private val onStreamAudioClick: (FileMetadata) -> Unit
) : ListAdapter<FileMetadata, FilesAdapter.FileViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val binding = ItemFileBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FileViewHolder(binding, onDownloadClick, onFileLongClick, onStreamAudioClick)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class FileViewHolder(
        private val binding: ItemFileBinding,
        private val onDownloadClick: (FileMetadata) -> Unit,
        private val onFileLongClick: (FileMetadata) -> Unit,
        private val onStreamAudioClick: (FileMetadata) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(file: FileMetadata) {
            binding.tvFileName.text = file.title ?: file.name

            val details = buildString {
                file.format?.let { append(it) }
                if (file.format != null && file.size != null) append(" • ")
                if (file.size != null) append(file.formattedSize)
            }
            binding.tvFileFormatAndSize.text = if (details.isNotEmpty()) details else "Original File"

            val iconRes = getIconForFormat(file.format, file.name)
            binding.ivFileIcon.setImageResource(iconRes)

            val fmt = (file.format ?: file.name).lowercase(Locale.US)
            val isAudio = fmt.contains("mp3") || fmt.contains("ogg") || fmt.contains("flac") || fmt.contains("vbr")
            if (isAudio) {
                binding.btnStreamAudio.visibility = View.VISIBLE
                binding.btnStreamAudio.setOnClickListener {
                    onStreamAudioClick(file)
                }
            } else {
                binding.btnStreamAudio.visibility = View.GONE
            }

            binding.btnCopyFileLink.setOnClickListener {
                onFileLongClick(file)
            }
            binding.btnDownloadFile.setOnClickListener {
                onDownloadClick(file)
            }
            binding.root.setOnClickListener {
                onDownloadClick(file)
            }
            binding.root.setOnLongClickListener {
                onFileLongClick(file)
                true
            }
        }

        private fun getIconForFormat(format: String?, fileName: String): Int {
            val fmt = (format ?: fileName).lowercase(Locale.US)
            return when {
                fmt.contains("pdf") || fmt.contains("epub") || fmt.contains("text") || fmt.contains("txt") -> R.drawable.ic_book
                fmt.contains("mp4") || fmt.contains("ogv") || fmt.contains("h.264") || fmt.contains("movie") || fmt.contains("video") -> R.drawable.ic_movie
                fmt.contains("mp3") || fmt.contains("flac") || fmt.contains("ogg") || fmt.contains("audio") || fmt.contains("vbr") -> R.drawable.ic_audio
                fmt.contains("zip") || fmt.contains("iso") || fmt.contains("exe") || fmt.contains("software") -> R.drawable.ic_software
                else -> R.drawable.ic_archive_logo
            }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<FileMetadata>() {
        override fun areItemsTheSame(oldItem: FileMetadata, newItem: FileMetadata): Boolean {
            return oldItem.name == newItem.name
        }

        override fun areContentsTheSame(oldItem: FileMetadata, newItem: FileMetadata): Boolean {
            return oldItem == newItem
        }
    }
}
