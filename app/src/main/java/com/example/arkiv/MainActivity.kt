package com.example.arkiv

import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import android.text.Editable
import android.text.TextWatcher
import android.view.HapticFeedbackConstants
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.arkiv.data.local.FavoritesManager
import com.example.arkiv.data.local.SearchHistoryManager
import com.example.arkiv.data.local.ThemeManager
import com.example.arkiv.data.local.WaybackHistoryManager
import com.example.arkiv.data.model.ArchiveItemDoc
import com.example.arkiv.data.model.FileMetadata
import com.example.arkiv.databinding.ActivityMainBinding
import com.example.arkiv.databinding.DialogAboutBinding
import com.example.arkiv.databinding.DialogItemDetailBinding
import com.example.arkiv.ui.ArchiveAdapter
import com.example.arkiv.ui.FilesAdapter
import com.example.arkiv.ui.ItemDetailUiState
import com.example.arkiv.ui.MainViewModel
import com.example.arkiv.ui.SearchUiState
import com.example.arkiv.ui.WaybackUiState
import com.example.arkiv.utils.AudioPlayerManager
import com.example.arkiv.utils.DateUtils
import com.example.arkiv.utils.NetworkMonitor
import com.example.arkiv.utils.PlaybackState
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var archiveAdapter: ArchiveAdapter
    private lateinit var favoritesManager: FavoritesManager
    private lateinit var searchHistoryManager: SearchHistoryManager
    private lateinit var waybackHistoryManager: WaybackHistoryManager
    private lateinit var themeManager: ThemeManager
    private lateinit var networkMonitor: NetworkMonitor
    private var selectedMediatype: String? = null
    private var isFavoritesTabActive: Boolean = false
    private var wasOffline: Boolean = false

    private val speechLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                binding.etSearch.setText(spokenText)
                performSearch()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        favoritesManager = FavoritesManager(this)
        searchHistoryManager = SearchHistoryManager(this)
        waybackHistoryManager = WaybackHistoryManager(this)
        themeManager = ThemeManager(this)
        networkMonitor = NetworkMonitor(this)

        themeManager.applySavedTheme()

        setupUI()
        observeViewModel()
        observeNetwork()
        observeAudioPlayer()
        handleDeepLink(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLink(intent)
    }

    private fun handleDeepLink(intent: Intent?) {
        val uri = intent?.data ?: return
        if (intent.action == Intent.ACTION_VIEW && uri.host == "archive.org" && uri.path?.startsWith("/details/") == true) {
            val identifier = uri.lastPathSegment
            if (!identifier.isNullOrBlank()) {
                binding.etSearch.setText(identifier)
                performSearch()
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        val colorOnPrimary = com.google.android.material.color.MaterialColors.getColor(
            binding.toolbar,
            com.google.android.material.R.attr.colorOnPrimary
        )
        binding.toolbar.overflowIcon?.setTint(colorOnPrimary)
        for (i in 0 until menu.size()) {
            menu.getItem(i).icon?.setTint(colorOnPrimary)
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.sort_relevance -> {
                viewModel.setSortOrder("score desc")
                Toast.makeText(this, "Sorted by Relevance", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.sort_downloads -> {
                viewModel.setSortOrder("downloads desc")
                Toast.makeText(this, "Sorted by Most Downloaded", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.sort_newest -> {
                viewModel.setSortOrder("date desc")
                Toast.makeText(this, "Sorted by Newest First", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.sort_oldest -> {
                viewModel.setSortOrder("date asc")
                Toast.makeText(this, "Sorted by Oldest First", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.sort_title -> {
                viewModel.setSortOrder("title asc")
                Toast.makeText(this, "Sorted by Title (A-Z)", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_theme -> {
                toggleThemeMode()
                true
            }
            R.id.action_about -> {
                showAboutDialog()
                true
            }
            R.id.action_clear_history -> {
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.dialog_clear_history_title)
                    .setMessage(R.string.dialog_clear_history_message)
                    .setPositiveButton(R.string.dialog_clear_history_confirm) { _, _ ->
                        searchHistoryManager.clearHistory()
                        waybackHistoryManager.clearHistory()
                        updateSearchHistoryAdapter()
                        updateWaybackHistoryChips()
                        Toast.makeText(this, "Search history cleared", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton(R.string.dialog_cancel, null)
                    .show()
                true
            }
            R.id.action_export_backup -> {
                val backupManager = com.example.arkiv.data.local.DataBackupManager(favoritesManager, searchHistoryManager)
                val json = backupManager.createBackupJson()
                copyToClipboard("Arkiv Collection Backup", json)
                Toast.makeText(this, "Collection backup copied to clipboard", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_import_backup -> {
                val clipboard = getSystemService(CLIPBOARD_SERVICE) as? ClipboardManager
                val json = clipboard?.primaryClip?.getItemAt(0)?.text?.toString() ?: ""
                val backupManager = com.example.arkiv.data.local.DataBackupManager(favoritesManager, searchHistoryManager)
                val success = backupManager.restoreBackupJson(json)
                val msg = if (success) "Collection backup restored successfully" else "Invalid backup JSON in clipboard"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                if (success) {
                    updateSearchHistoryAdapter()
                    if (isFavoritesTabActive) showFavoritesList()
                }
                true
            }
            R.id.action_offline_library -> {
                val offlineManager = com.example.arkiv.data.local.OfflineStorageManager(this)
                val files = offlineManager.getDownloadedFiles()
                val totalBytes = offlineManager.getUsedStorageBytes()
                val sizeMb = totalBytes / (1024.0 * 1024.0)
                val itemsSummary = if (files.isEmpty()) {
                    "No downloaded archive files found in downloads directory."
                } else {
                    files.joinToString("\n• ") { "${it.name} (${String.format(Locale.US, "%.1f MB", it.sizeBytes / (1024.0 * 1024.0))})" }.let { "Total Usage: ${String.format(Locale.US, "%.1f MB", sizeMb)}\n\n• $it" }
                }
                MaterialAlertDialogBuilder(this)
                    .setTitle("Offline Library Explorer")
                    .setMessage(itemsSummary)
                    .setPositiveButton("Close", null)
                    .show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupUI() {
        updateSearchHistoryAdapter()
        updateWaybackHistoryChips()

        binding.tilSearch.setStartIconOnClickListener {
            try {
                val intent = Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL, android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT, "Speak search query")
                }
                speechLauncher.launch(intent)
            } catch (_: Exception) {
                Toast.makeText(this, "Voice search unavailable on this device", Toast.LENGTH_SHORT).show()
            }
        }

        // Setup Search RecyclerView
        archiveAdapter = ArchiveAdapter(
            onItemClick = { doc ->
                showItemDetailDialog(doc)
            },
            onItemLongClick = { doc ->
                copyToClipboard("Archive Item Link", doc.archiveUrl)
            },
            onFavoriteClick = { doc ->
                binding.main.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                val isFav = favoritesManager.toggleFavorite(doc)
                val msg = if (isFav) getString(R.string.toast_added_favorites) else getString(R.string.toast_removed_favorites)
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                if (isFavoritesTabActive) {
                    showFavoritesList()
                }
            },
            isFavoriteCheck = { identifier ->
                favoritesManager.isFavorite(identifier)
            },
            onShareClick = { doc ->
                shareUrl(doc.title, doc.archiveUrl)
            }
        )

        binding.fabScrollToTop.setOnClickListener {
            binding.rvSearchResults.smoothScrollToPosition(0)
        }

        val layoutManager = LinearLayoutManager(this@MainActivity)
        binding.rvSearchResults.apply {
            this.layoutManager = layoutManager
            adapter = archiveAdapter
            itemAnimator = DefaultItemAnimator()
            setHasFixedSize(true)
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val pastVisibleItems = layoutManager.findFirstVisibleItemPosition()
                    binding.fabScrollToTop.visibility = if (pastVisibleItems > 4) View.VISIBLE else View.GONE
                    if (dy > 0 && !isFavoritesTabActive) {
                        val visibleItemCount = layoutManager.childCount
                        val totalItemCount = layoutManager.itemCount
                        if ((visibleItemCount + pastVisibleItems) >= totalItemCount - 5) {
                            viewModel.loadNextPage()
                        }
                    }
                }
            })
        }

        // Swipe To Refresh
        binding.swipeRefresh.setOnRefreshListener {
            binding.main.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            if (isFavoritesTabActive) {
                showFavoritesList()
                binding.swipeRefresh.isRefreshing = false
            } else {
                viewModel.refresh()
            }
        }

        // Setup Mode Toggle (Search vs Wayback Machine vs Favorites)
        binding.toggleGroupMode.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnTabSearch -> {
                        isFavoritesTabActive = false
                        binding.layoutSearchSection.visibility = View.VISIBLE
                        binding.layoutWaybackSection.visibility = View.GONE
                        binding.tilSearch.visibility = View.VISIBLE
                        binding.tilSearch.hint = getString(R.string.search_hint)
                    }
                    R.id.btnTabWayback -> {
                        isFavoritesTabActive = false
                        binding.layoutSearchSection.visibility = View.GONE
                        binding.layoutWaybackSection.visibility = View.VISIBLE
                    }
                    R.id.btnTabFavorites -> {
                        isFavoritesTabActive = true
                        binding.layoutSearchSection.visibility = View.VISIBLE
                        binding.layoutWaybackSection.visibility = View.GONE
                        binding.tilSearch.visibility = View.VISIBLE
                        binding.tilSearch.hint = "Filter saved favorites..."
                        showFavoritesList(binding.etSearch.text?.toString())
                    }
                }
            }
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (isFavoritesTabActive) {
                    showFavoritesList(s?.toString())
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Search Input Listener
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                if (isFavoritesTabActive) {
                    showFavoritesList(binding.etSearch.text?.toString())
                    hideKeyboard()
                } else {
                    performSearch()
                }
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
            if (binding.etSearch.text?.isNotBlank() == true && !isFavoritesTabActive) {
                performSearch()
            }
        }

        // Preset Suggestion Chips
        binding.chipPresetNasa.setOnClickListener {
            binding.etSearch.setText(R.string.preset_nasa)
            performSearch()
        }
        binding.chipPresetRadio.setOnClickListener {
            binding.etSearch.setText(R.string.preset_old_radio)
            performSearch()
        }
        binding.chipPresetFilms.setOnClickListener {
            binding.etSearch.setText(R.string.preset_classic_films)
            performSearch()
        }
        binding.chipPresetMsdos.setOnClickListener {
            binding.etSearch.setText(R.string.preset_msdos)
            performSearch()
        }
        binding.chipTodayInHistory.setOnClickListener {
            val query = com.example.arkiv.utils.TodayInHistoryHelper.buildTodayInHistoryQuery()
            binding.etSearch.setText(query)
            performSearch()
        }

        binding.cardCatBooks.setOnClickListener {
            selectedMediatype = "texts"
            binding.chipGroupFilter.check(R.id.chipTexts)
            binding.etSearch.setText("library")
            performSearch()
        }
        binding.cardCatMovies.setOnClickListener {
            selectedMediatype = "movies"
            binding.chipGroupFilter.check(R.id.chipMovies)
            binding.etSearch.setText("films")
            performSearch()
        }
        binding.cardCatAudio.setOnClickListener {
            selectedMediatype = "audio"
            binding.chipGroupFilter.check(R.id.chipAudio)
            binding.etSearch.setText("music")
            performSearch()
        }
        binding.cardCatSoftware.setOnClickListener {
            selectedMediatype = "software"
            binding.chipGroupFilter.check(R.id.chipSoftware)
            binding.etSearch.setText("games")
            performSearch()
        }
        binding.btnExploreFeatured.setOnClickListener {
            binding.etSearch.setText("NASA Apollo")
            performSearch()
        }

        // Wayback Quick Suggestions
        binding.chipWaybackGoogle.setOnClickListener {
            binding.etWaybackUrl.setText("google.com")
            binding.btnCheckWayback.performClick()
        }
        binding.chipWaybackWikipedia.setOnClickListener {
            binding.etWaybackUrl.setText("wikipedia.org")
            binding.btnCheckWayback.performClick()
        }
        binding.chipWaybackApple.setOnClickListener {
            binding.etWaybackUrl.setText("apple.com")
            binding.btnCheckWayback.performClick()
        }
        binding.chipWaybackGeocities.setOnClickListener {
            binding.etWaybackUrl.setText("geocities.com")
            binding.btnCheckWayback.performClick()
        }

        // Retry Action Button
        binding.btnRetrySearch.setOnClickListener {
            performSearch()
        }

        // Wayback Check Listener
        binding.btnCheckWayback.setOnClickListener {
            var url = binding.etWaybackUrl.text?.toString()?.trim()?.trimEnd('/') ?: ""
            if (url.isNotEmpty()) {
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    url = "https://$url"
                }
                waybackHistoryManager.addUrl(url)
                updateWaybackHistoryChips()
                viewModel.checkWaybackUrl(url)
            } else {
                Toast.makeText(this, getString(R.string.toast_enter_url), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateWaybackHistoryChips() {
        binding.chipGroupWaybackHistory.removeAllViews()
        val history = waybackHistoryManager.getHistory().take(5)
        for (url in history) {
            val chip = com.google.android.material.chip.Chip(this).apply {
                text = url.replace("https://", "").replace("http://", "").trimEnd('/')
                setOnClickListener {
                    binding.etWaybackUrl.setText(url)
                    binding.btnCheckWayback.performClick()
                }
                setOnLongClickListener {
                    val current = waybackHistoryManager.getHistory().toMutableList()
                    current.remove(url)
                    waybackHistoryManager.clearHistory()
                    for (u in current.reversed()) {
                        waybackHistoryManager.addUrl(u)
                    }
                    updateWaybackHistoryChips()
                    Toast.makeText(context, "Removed from history", Toast.LENGTH_SHORT).show()
                    true
                }
            }
            binding.chipGroupWaybackHistory.addView(chip)
        }
    }

    private fun updateSearchHistoryAdapter() {
        val history = searchHistoryManager.getHistory()
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, history)
        binding.etSearch.setAdapter(adapter)
    }

    private fun showFavoritesList(filterQuery: String? = null) {
        val allFavorites = favoritesManager.getFavorites()
        binding.pbSearchLoading.visibility = View.GONE
        binding.layoutIdleDiscovery.visibility = View.GONE

        val query = filterQuery?.trim()?.lowercase(Locale.US) ?: ""
        val filtered = if (query.isNotBlank()) {
            allFavorites.filter {
                it.title.lowercase(Locale.US).contains(query) ||
                it.creator.toString().lowercase(Locale.US).contains(query) ||
                it.identifier.lowercase(Locale.US).contains(query)
            }
        } else {
            allFavorites
        }

        if (filtered.isEmpty()) {
            binding.tvSearchStatus.visibility = View.VISIBLE
            binding.tvSearchStatus.text = if (allFavorites.isEmpty()) {
                getString(R.string.search_no_favorites)
            } else {
                "No matching favorites found"
            }
            binding.rvSearchResults.visibility = View.GONE
            binding.tvResultsCount.visibility = View.GONE
        } else {
            binding.tvSearchStatus.visibility = View.GONE
            binding.rvSearchResults.visibility = View.VISIBLE
            binding.tvResultsCount.visibility = View.VISIBLE
            binding.tvResultsCount.text = getString(R.string.search_results_count, filtered.size)
            archiveAdapter.submitList(filtered)
        }
    }

    private fun performSearch() {
        isFavoritesTabActive = false
        val query = binding.etSearch.text?.toString()?.trim()
        if (!query.isNullOrBlank()) {
            hideKeyboard()
            searchHistoryManager.addQuery(query)
            updateSearchHistoryAdapter()
            viewModel.search(query, selectedMediatype)
        } else {
            Toast.makeText(this, getString(R.string.toast_enter_query), Toast.LENGTH_SHORT).show()
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as? android.view.inputmethod.InputMethodManager
        imm?.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.searchState.collect { state ->
                        if (!isFavoritesTabActive) {
                            handleSearchUiState(state)
                        }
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

    private fun observeNetwork() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                networkMonitor.isConnected.collect { isConnected ->
                    binding.tvOfflineWarning.visibility = if (isConnected) View.GONE else View.VISIBLE
                    if (isConnected && wasOffline) {
                        wasOffline = false
                        viewModel.refresh()
                    } else if (!isConnected) {
                        wasOffline = true
                    }
                }
            }
        }
    }

    private fun observeAudioPlayer() {
        binding.btnCloseAudioPlayer.setOnClickListener {
            AudioPlayerManager.stopAudio()
        }
        binding.btnPlayPauseAudioPlayer.setOnClickListener {
            AudioPlayerManager.togglePlayPause()
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                AudioPlayerManager.playbackState.collect { state ->
                    when (state) {
                        is PlaybackState.Playing -> {
                            binding.cardAudioPlayerBar.visibility = View.VISIBLE
                            binding.tvAudioPlayerTitle.text = state.title
                            binding.btnPlayPauseAudioPlayer.setImageResource(R.drawable.ic_audio)
                        }
                        is PlaybackState.Paused -> {
                            binding.cardAudioPlayerBar.visibility = View.VISIBLE
                            binding.tvAudioPlayerTitle.text = state.title
                            binding.btnPlayPauseAudioPlayer.setImageResource(R.drawable.ic_search)
                        }
                        else -> {
                            binding.cardAudioPlayerBar.visibility = View.GONE
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        AudioPlayerManager.stopAudio()
    }

    private fun handleSearchUiState(state: SearchUiState) {
        binding.swipeRefresh.isRefreshing = false
        when (state) {
            is SearchUiState.Idle -> {
                binding.layoutIdleDiscovery.visibility = View.VISIBLE
                binding.pbSearchLoading.visibility = View.GONE
                binding.btnRetrySearch.visibility = View.GONE
                binding.tvSearchStatus.visibility = View.GONE
                binding.rvSearchResults.visibility = View.GONE
                binding.tvResultsCount.visibility = View.GONE
            }
            is SearchUiState.Loading -> {
                binding.layoutIdleDiscovery.visibility = View.GONE
                binding.pbSearchLoading.visibility = View.VISIBLE
                binding.btnRetrySearch.visibility = View.GONE
                binding.tvSearchStatus.visibility = View.GONE
                binding.rvSearchResults.visibility = View.GONE
                binding.tvResultsCount.visibility = View.GONE
            }
            is SearchUiState.Success -> {
                binding.layoutIdleDiscovery.visibility = View.GONE
                binding.pbSearchLoading.visibility = View.GONE
                binding.btnRetrySearch.visibility = View.GONE
                if (state.items.isEmpty()) {
                    binding.tvSearchStatus.visibility = View.VISIBLE
                    binding.tvSearchStatus.text = getString(R.string.search_no_results)
                    binding.rvSearchResults.visibility = View.GONE
                    binding.tvResultsCount.visibility = View.GONE
                } else {
                    binding.tvSearchStatus.visibility = View.GONE
                    binding.rvSearchResults.visibility = View.VISIBLE
                    binding.tvResultsCount.visibility = View.VISIBLE
                    binding.tvResultsCount.text = getString(R.string.search_results_count, state.items.size)
                    archiveAdapter.submitList(state.items)
                }
            }
            is SearchUiState.Error -> {
                binding.layoutIdleDiscovery.visibility = View.GONE
                binding.pbSearchLoading.visibility = View.GONE
                binding.btnRetrySearch.visibility = View.VISIBLE
                binding.tvSearchStatus.visibility = View.VISIBLE
                binding.tvSearchStatus.text = getString(R.string.search_error_prefix, state.message)
                binding.rvSearchResults.visibility = View.GONE
                binding.tvResultsCount.visibility = View.GONE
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
                    val snapshotUrl = snapshot.url
                    val formattedTime = DateUtils.formatWaybackTimestamp(snapshot.timestamp)
                    val httpStatus = snapshot.status?.toIntOrNull() ?: 200
                    val statusColor = when (httpStatus) {
                        in 200..299 -> ContextCompat.getColor(this, android.R.color.holo_green_dark)
                        in 300..399 -> ContextCompat.getColor(this, android.R.color.holo_blue_dark)
                        in 400..499 -> ContextCompat.getColor(this, android.R.color.holo_orange_dark)
                        else -> ContextCompat.getColor(this, android.R.color.holo_red_dark)
                    }
                    binding.tvWaybackStatus.setTextColor(statusColor)
                    binding.tvWaybackStatus.text = getString(R.string.wayback_snapshot_available, snapshot.status ?: "200")
                    binding.tvWaybackTimestamp.text = getString(R.string.wayback_timestamp, formattedTime)
                    binding.btnPreviewWaybackInApp.setOnClickListener {
                        showInAppWebViewDialog(snapshotUrl, "Web Snapshot Preview")
                    }
                    binding.btnOpenWaybackUrl.setOnClickListener {
                        openInBrowser(snapshotUrl)
                    }
                    binding.btnShareWaybackUrl.setOnClickListener {
                        shareUrl("Wayback Machine Snapshot", snapshotUrl)
                    }
                    binding.btnPreviewWaybackInApp.isEnabled = true
                    binding.btnOpenWaybackUrl.isEnabled = true
                    binding.btnShareWaybackUrl.isEnabled = true
                } else {
                    binding.tvWaybackStatus.text = getString(R.string.wayback_snapshot_unavailable)
                    binding.tvWaybackTimestamp.text = ""
                    binding.btnPreviewWaybackInApp.isEnabled = false
                    binding.btnOpenWaybackUrl.isEnabled = false
                    binding.btnShareWaybackUrl.isEnabled = false
                }
            }
            is WaybackUiState.Error -> {
                binding.pbWaybackLoading.visibility = View.GONE
                binding.cardWaybackResult.visibility = View.VISIBLE
                binding.tvWaybackStatus.text = getString(R.string.wayback_error_prefix, state.message)
                binding.tvWaybackTimestamp.text = ""
                binding.btnPreviewWaybackInApp.isEnabled = false
                binding.btnOpenWaybackUrl.isEnabled = false
                binding.btnShareWaybackUrl.isEnabled = false
            }
        }
    }

    @android.annotation.SuppressLint("SetJavaScriptEnabled")
    private fun showInAppWebViewDialog(url: String, title: String) {
        val dialog = BottomSheetDialog(this)
        val webView = android.webkit.WebView(this).apply {
            layoutParams = android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                1600
            )
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            webViewClient = android.webkit.WebViewClient()
            loadUrl(url)
        }
        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            val header = android.widget.TextView(this@MainActivity).apply {
                text = title
                setTextAppearance(com.google.android.material.R.style.TextAppearance_Material3_TitleMedium)
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(16, 16, 16, 16)
            }
            addView(header)
            addView(webView)
        }
        dialog.setContentView(container)
        dialog.show()
    }

    private fun showItemDetailDialog(doc: ArchiveItemDoc) {
        val dialog = BottomSheetDialog(this)
        val dialogBinding = DialogItemDetailBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        var allFiles = emptyList<FileMetadata>()

        dialogBinding.tvDetailTitle.text = doc.title
        dialogBinding.tvDetailCreator.text = doc.creator?.let { "Creator: $it" } ?: "ID: ${doc.identifier}"
        dialogBinding.tvDetailDescription.text = doc.description ?: getString(R.string.detail_no_description)

        dialogBinding.chipGroupCollections.removeAllViews()
        if (doc.rawCollection != null) {
            val rawStr = doc.rawCollection.toString().replace("\"", "").replace("[", "").replace("]", "")
            val collections = rawStr.split(",").map { it.trim() }.filter { it.isNotBlank() }
            for (colName in collections) {
                val chip = com.google.android.material.chip.Chip(this).apply {
                    text = "Collection: $colName"
                    setChipIconResource(R.drawable.ic_filter)
                    setOnClickListener {
                        dialog.dismiss()
                        binding.etSearch.setText("collection:($colName)")
                        performSearch()
                    }
                }
                dialogBinding.chipGroupCollections.addView(chip)
            }
        }

        if (!doc.description.isNullOrBlank()) {
            dialogBinding.btnToggleDescription.visibility = View.VISIBLE
            dialogBinding.btnToggleDescription.setOnClickListener {
                if (dialogBinding.tvDetailDescription.maxLines == 3) {
                    dialogBinding.tvDetailDescription.maxLines = Int.MAX_VALUE
                    dialogBinding.btnToggleDescription.text = getString(R.string.action_read_less)
                } else {
                    dialogBinding.tvDetailDescription.maxLines = 3
                    dialogBinding.btnToggleDescription.text = getString(R.string.action_read_more)
                }
            }
        }

        dialogBinding.btnAiSummary.setOnClickListener {
            val description = doc.description ?: getString(R.string.detail_no_description)
            val summary = com.example.arkiv.utils.AiSummarizerHelper.generateSummary(description)
            MaterialAlertDialogBuilder(this)
                .setTitle("AI Summary Insights")
                .setMessage(summary)
                .setPositiveButton("Copy Summary") { _, _ ->
                    copyToClipboard("AI Summary", summary)
                    Toast.makeText(this, "Summary copied to clipboard", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Close", null)
                .show()
        }

        dialogBinding.btnOpenArchive.setOnClickListener {
            openInBrowser(doc.archiveUrl)
        }
        dialogBinding.btnShareArchive.setOnClickListener {
            shareUrl(doc.title, doc.archiveUrl)
        }
        dialogBinding.btnCopyIdentifier.setOnClickListener {
            copyToClipboard("Archive Identifier", doc.identifier)
            Toast.makeText(this, getString(R.string.toast_id_copied), Toast.LENGTH_SHORT).show()
        }
        dialogBinding.btnCopySummary.setOnClickListener {
            val summary = buildString {
                append("Title: ").appendLine(doc.title)
                if (!doc.creator.isNullOrBlank()) append("Creator: ").appendLine(doc.creator)
                append("ID: ").appendLine(doc.identifier)
                append("URL: ").appendLine(doc.archiveUrl)
                append("Source: Internet Archive (Arkiv)")
            }
            copyToClipboard("Item Summary", summary)
            Toast.makeText(this, getString(R.string.toast_summary_copied), Toast.LENGTH_SHORT).show()
        }

        val filesAdapter = FilesAdapter(
            onDownloadClick = { file ->
                val downloadUrl = file.getDownloadUrl(doc.identifier)
                downloadFileWithManager(file.name, downloadUrl)
            },
            onFileLongClick = { file ->
                val downloadUrl = file.getDownloadUrl(doc.identifier)
                copyToClipboard("Direct File Download Link", downloadUrl)
            },
            onStreamAudioClick = { file ->
                val streamUrl = file.getDownloadUrl(doc.identifier)
                AudioPlayerManager.playAudio(streamUrl, file.title ?: file.name)
                Toast.makeText(this, "Streaming: ${file.title ?: file.name}", Toast.LENGTH_SHORT).show()
            }
        )
        dialogBinding.rvFiles.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            addItemDecoration(DividerItemDecoration(this@MainActivity, LinearLayoutManager.VERTICAL))
            adapter = filesAdapter
        }

        fun updateFilesDisplay(list: List<FileMetadata>) {
            if (list.isEmpty()) {
                dialogBinding.tvNoFilesStatus.visibility = View.VISIBLE
                dialogBinding.rvFiles.visibility = View.GONE
            } else {
                dialogBinding.tvNoFilesStatus.visibility = View.GONE
                dialogBinding.rvFiles.visibility = View.VISIBLE
                filesAdapter.submitList(list)
            }
        }

        dialogBinding.chipGroupFileFormatFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            val filterFmt = when (checkedIds.firstOrNull()) {
                R.id.chipFilePdf -> "pdf"
                R.id.chipFileAudio -> "mp3"
                R.id.chipFileVideo -> "mp4"
                else -> null
            }
            if (filterFmt == null) {
                updateFilesDisplay(allFiles)
            } else {
                val filtered = allFiles.filter {
                    (it.format ?: it.name).lowercase(Locale.US).contains(filterFmt) ||
                    (it.format ?: it.name).lowercase(Locale.US).contains("vbr")
                }
                updateFilesDisplay(filtered)
            }
        }

        dialogBinding.etFileFilter.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim()?.lowercase(Locale.US) ?: ""
                if (query.isEmpty()) {
                    updateFilesDisplay(allFiles)
                } else {
                    val filtered = allFiles.filter {
                        (it.title ?: it.name).lowercase(Locale.US).contains(query) ||
                        (it.format ?: "").lowercase(Locale.US).contains(query)
                    }
                    updateFilesDisplay(filtered)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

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
                            allFiles = state.metadataResponse.files

                            val statsText = buildString {
                                if (views != null && views.views > 0) {
                                    append("Views: ${DateUtils.formatCompactNumber(views.views)}")
                                } else if (doc.downloads > 0) {
                                    append("Downloads: ${DateUtils.formatCompactNumber(doc.downloads)}")
                                }
                                if (allFiles.isNotEmpty()) {
                                    if (isNotEmpty()) append(" | ")
                                    append("Files: ${allFiles.size}")
                                }
                            }
                            dialogBinding.tvDetailStats.text = statsText

                            val totalBytes = allFiles.sumOf { it.size?.toLongOrNull() ?: 0L }
                            if (totalBytes > 0) {
                                val formatted = when {
                                    totalBytes >= 1_073_741_824 -> String.format(Locale.US, "%.2f GB", totalBytes / 1_073_741_824.0)
                                    totalBytes >= 1_048_576 -> String.format(Locale.US, "%.2f MB", totalBytes / 1_048_576.0)
                                    totalBytes >= 1024 -> String.format(Locale.US, "%.2f KB", totalBytes / 1024.0)
                                    else -> "$totalBytes B"
                                }
                                dialogBinding.tvTotalFileSize.text = getString(R.string.total_file_size, formatted)
                                dialogBinding.tvTotalFileSize.visibility = View.VISIBLE
                            } else {
                                dialogBinding.tvTotalFileSize.visibility = View.GONE
                            }

                            if (metadata?.description != null) {
                                dialogBinding.tvDetailDescription.text = metadata.description
                            }

                            if (!metadata?.licenseUrl.isNullOrBlank()) {
                                dialogBinding.chipLicense.visibility = View.VISIBLE
                                dialogBinding.chipLicense.text = "License Info"
                                dialogBinding.chipLicense.setOnClickListener {
                                    openInBrowser(metadata.licenseUrl)
                                }
                            } else {
                                dialogBinding.chipLicense.visibility = View.GONE
                            }

                            updateFilesDisplay(allFiles)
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

        dialog.setOnDismissListener {
            AudioPlayerManager.stopAudio()
        }

        dialog.show()
    }

    private fun showAboutDialog() {
        val aboutBinding = DialogAboutBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(this)
            .setView(aboutBinding.root)
            .setPositiveButton("Close") { d, _ -> d.dismiss() }
            .create()

        aboutBinding.tvAboutVersion.text = "Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
        aboutBinding.btnOpenGithub.setOnClickListener {
            openInBrowser("https://github.com/ShashankS1011/Arkiv")
        }
        aboutBinding.btnOpenArchiveOrg.setOnClickListener {
            openInBrowser("https://archive.org")
        }

        dialog.show()
    }

    private fun copyToClipboard(label: String, text: String) {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, getString(R.string.toast_copied_clipboard), Toast.LENGTH_SHORT).show()
    }

    private fun toggleThemeMode() {
        val currentNightMode = resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
        themeManager.toggleTheme(currentNightMode)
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
            val primaryColor = com.google.android.material.color.MaterialColors.getColor(
                binding.root,
                androidx.appcompat.R.attr.colorPrimary
            )
            val customTabColorScheme = androidx.browser.customtabs.CustomTabColorSchemeParams.Builder()
                .setToolbarColor(primaryColor)
                .build()
            val customTabsIntent = CustomTabsIntent.Builder()
                .setDefaultColorSchemeParams(customTabColorScheme)
                .setShowTitle(true)
                .build()
            customTabsIntent.launchUrl(this, url.toUri())
        } catch (_: Exception) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, getString(R.string.toast_unable_open_url, e.localizedMessage ?: "Invalid URL"), Toast.LENGTH_SHORT).show()
            }
        }
    }
}
