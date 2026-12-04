package com.example.arkiv

import android.app.DownloadManager
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.arkiv.data.model.ArchiveItemDoc
import com.example.arkiv.databinding.ActivityMainBinding
import com.example.arkiv.databinding.DialogItemDetailBinding
import com.example.arkiv.ui.ArchiveAdapter
import com.example.arkiv.ui.FilesAdapter
import com.example.arkiv.ui.ItemDetailUiState
import com.example.arkiv.ui.MainViewModel
import com.example.arkiv.ui.SearchUiState
import com.example.arkiv.ui.WaybackUiState
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var archiveAdapter: ArchiveAdapter
    private var selectedMediatype: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        // Setup Search RecyclerView
        archiveAdapter = ArchiveAdapter { doc ->
            showItemDetailDialog(doc)
        }
        val layoutManager = LinearLayoutManager(this@MainActivity)
        binding.rvSearchResults.apply {
            this.layoutManager = layoutManager
            adapter = archiveAdapter
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    if (dy > 0) {
                        val visibleItemCount = layoutManager.childCount
                        val totalItemCount = layoutManager.itemCount
                        val pastVisibleItems = layoutManager.findFirstVisibleItemPosition()
                        if ((visibleItemCount + pastVisibleItems) >= totalItemCount - 5) {
                            viewModel.loadNextPage()
                        }
                    }
                }
            })
        }

        // Swipe To Refresh
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refresh()
        }

        // Setup Mode Toggle (Search vs Wayback Machine)
        binding.toggleGroupMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnTabSearch -> {
                        binding.layoutSearchSection.visibility = View.VISIBLE
                        binding.layoutWaybackSection.visibility = View.GONE
                    }
                    R.id.btnTabWayback -> {
                        binding.layoutSearchSection.visibility = View.GONE
                        binding.layoutWaybackSection.visibility = View.VISIBLE
                    }
                }
            }
        }

        // Search Input Listener
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else {
                false
            }
        }

        // Chip Filter Listener
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedMediatype = when (checkedIds.firstOrNull()) {
                R.id.chipTexts -> "texts"
                R.id.chipMovies -> "movies"
                R.id.chipAudio -> "audio"
                R.id.chipSoftware -> "software"
                else -> null
            }
            if (binding.etSearch.text?.isNotBlank() == true) {
                performSearch()
            }
        }

        // Preset Suggestion Chips
        binding.chipPresetNasa.setOnClickListener {
            binding.etSearch.setText("nasa")
            performSearch()
        }
        binding.chipPresetRadio.setOnClickListener {
            binding.etSearch.setText("old time radio")
            performSearch()
        }
        binding.chipPresetFilms.setOnClickListener {
            binding.etSearch.setText("classic films")
            performSearch()
        }
        binding.chipPresetMsdos.setOnClickListener {
            binding.etSearch.setText("msdos games")
            performSearch()
        }

        // Wayback Check Listener
        binding.btnCheckWayback.setOnClickListener {
            val url = binding.etWaybackUrl.text?.toString()?.trim()
            if (!url.isNullOrBlank()) {
                viewModel.checkWaybackUrl(url)
            } else {
                Toast.makeText(this, getString(R.string.toast_enter_url), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun performSearch() {
        val query = binding.etSearch.text?.toString()?.trim()
        if (!query.isNullOrBlank()) {
            viewModel.search(query, selectedMediatype)
        } else {
            Toast.makeText(this, getString(R.string.toast_enter_query), Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.searchState.collect { state ->
                        handleSearchUiState(state)
                    }
                }
                launch {
                    viewModel.waybackState.collect { state ->
                        handleWaybackUiState(state)
                    }
                }
            }
        }
    }

    private fun handleSearchUiState(state: SearchUiState) {
        binding.swipeRefresh.isRefreshing = false
        when (state) {
            is SearchUiState.Idle -> {
                binding.pbSearchLoading.visibility = View.GONE
                binding.tvSearchStatus.visibility = View.VISIBLE
                binding.tvSearchStatus.text = getString(R.string.search_status_prompt)
                binding.rvSearchResults.visibility = View.GONE
            }
            is SearchUiState.Loading -> {
                binding.pbSearchLoading.visibility = View.VISIBLE
                binding.tvSearchStatus.visibility = View.GONE
                binding.rvSearchResults.visibility = View.GONE
            }
            is SearchUiState.Success -> {
                binding.pbSearchLoading.visibility = View.GONE
                if (state.items.isEmpty()) {
                    binding.tvSearchStatus.visibility = View.VISIBLE
                    binding.tvSearchStatus.text = getString(R.string.search_no_results)
                    binding.rvSearchResults.visibility = View.GONE
                } else {
                    binding.tvSearchStatus.visibility = View.GONE
                    binding.rvSearchResults.visibility = View.VISIBLE
                    archiveAdapter.submitList(state.items)
                }
            }
            is SearchUiState.Error -> {
                binding.pbSearchLoading.visibility = View.GONE
                binding.tvSearchStatus.visibility = View.VISIBLE
                binding.tvSearchStatus.text = getString(R.string.search_error_prefix, state.message)
                binding.rvSearchResults.visibility = View.GONE
            }
        }
    }

    private fun handleWaybackUiState(state: WaybackUiState) {
        when (state) {
            is WaybackUiState.Idle -> {
                binding.pbWaybackLoading.visibility = View.GONE
                binding.cardWaybackResult.visibility = View.GONE
            }
            is WaybackUiState.Loading -> {
                binding.pbWaybackLoading.visibility = View.VISIBLE
                binding.cardWaybackResult.visibility = View.GONE
            }
            is WaybackUiState.Success -> {
                binding.pbWaybackLoading.visibility = View.GONE
                binding.cardWaybackResult.visibility = View.VISIBLE

                val snapshot = state.waybackResponse.archivedSnapshots?.closest
                if (snapshot != null && snapshot.available && !snapshot.url.isNullOrBlank()) {
                    binding.tvWaybackStatus.text = getString(R.string.wayback_snapshot_available, snapshot.status ?: "200")
                    binding.tvWaybackTimestamp.text = getString(R.string.wayback_timestamp, snapshot.timestamp ?: "Unknown")
                    binding.btnOpenWaybackUrl.setOnClickListener {
                        openInBrowser(snapshot.url)
                    }
                    binding.btnOpenWaybackUrl.isEnabled = true
                } else {
                    binding.tvWaybackStatus.text = getString(R.string.wayback_snapshot_unavailable)
                    binding.tvWaybackTimestamp.text = ""
                    binding.btnOpenWaybackUrl.isEnabled = false
                }
            }
            is WaybackUiState.Error -> {
                binding.pbWaybackLoading.visibility = View.GONE
                binding.cardWaybackResult.visibility = View.VISIBLE
                binding.tvWaybackStatus.text = getString(R.string.wayback_error_prefix, state.message)
                binding.tvWaybackTimestamp.text = ""
                binding.btnOpenWaybackUrl.isEnabled = false
            }
        }
    }

    private fun showItemDetailDialog(doc: ArchiveItemDoc) {
        val dialog = BottomSheetDialog(this)
        val dialogBinding = DialogItemDetailBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        dialogBinding.tvDetailTitle.text = doc.title
        dialogBinding.tvDetailCreator.text = doc.creator?.let { "Creator: $it" } ?: "ID: ${doc.identifier}"
        dialogBinding.tvDetailDescription.text = doc.description ?: getString(R.string.detail_no_description)

        dialogBinding.btnOpenArchive.setOnClickListener {
            openInBrowser(doc.archiveUrl)
        }
        dialogBinding.btnShareArchive.setOnClickListener {
            shareUrl(doc.title, doc.archiveUrl)
        }

        val filesAdapter = FilesAdapter { file ->
            val downloadUrl = file.getDownloadUrl(doc.identifier)
            downloadFileWithManager(file.name, downloadUrl)
        }
        dialogBinding.rvFiles.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            addItemDecoration(DividerItemDecoration(this@MainActivity, LinearLayoutManager.VERTICAL))
            adapter = filesAdapter
        }

        // Fetch detailed metadata and files for this item
        viewModel.loadItemDetail(doc.identifier)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.itemDetailState.collect { state ->
                    when (state) {
                        is ItemDetailUiState.Loading -> {
                            dialogBinding.pbFilesLoading.visibility = View.VISIBLE
                        }
                        is ItemDetailUiState.Success -> {
                            dialogBinding.pbFilesLoading.visibility = View.GONE

                            val metadata = state.metadataResponse.metadata
                            val views = state.viewsResponse

                            val statsText = buildString {
                                if (views != null && views.views > 0) {
                                    append(String.format(Locale.US, "Views: %,d", views.views))
                                } else if (doc.downloads > 0) {
                                    append(String.format(Locale.US, "Downloads: %,d", doc.downloads))
                                }
                                if (state.metadataResponse.files.isNotEmpty()) {
                                    if (isNotEmpty()) append(" | ")
                                    append("Files: ${state.metadataResponse.files.size}")
                                }
                            }
                            dialogBinding.tvDetailStats.text = statsText

                            if (metadata?.description != null) {
                                dialogBinding.tvDetailDescription.text = metadata.description
                            }

                            filesAdapter.submitList(state.metadataResponse.files)
                        }
                        is ItemDetailUiState.Error -> {
                            dialogBinding.pbFilesLoading.visibility = View.GONE
                            Toast.makeText(this@MainActivity, state.message, Toast.LENGTH_SHORT).show()
                        }
                        is ItemDetailUiState.Idle -> {
                            dialogBinding.pbFilesLoading.visibility = View.GONE
                        }
                    }
                }
            }
        }

        dialog.show()
    }

    private fun downloadFileWithManager(fileName: String, url: String) {
        try {
            val request = DownloadManager.Request(url.toUri())
                .setTitle(fileName)
                .setDescription("Downloading from Internet Archive")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                .setAllowedOverMetered(true)

            val downloadManager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            downloadManager.enqueue(request)
            Toast.makeText(this, getString(R.string.toast_download_started, fileName), Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            // Fallback to opening in browser if DownloadManager fails or is disabled
            openInBrowser(url)
        }
    }

    private fun shareUrl(title: String, url: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$title - $url")
        }
        startActivity(Intent.createChooser(shareIntent, "Share Archive Item"))
    }

    private fun openInBrowser(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.toast_unable_open_url, e.localizedMessage ?: "Invalid URL"), Toast.LENGTH_SHORT).show()
        }
    }
}
