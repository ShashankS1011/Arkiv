package com.example.arkiv.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.arkiv.data.model.ArchiveItemDoc
import com.example.arkiv.data.model.ItemMetadataResponse
import com.example.arkiv.data.model.ItemViewsResponse
import com.example.arkiv.data.model.WaybackResponse
import com.example.arkiv.data.repository.InternetArchiveRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SearchUiState {
    object Idle : SearchUiState
    object Loading : SearchUiState
    data class Success(val items: List<ArchiveItemDoc>, val isRefreshing: Boolean = false) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

sealed interface ItemDetailUiState {
    object Idle : ItemDetailUiState
    object Loading : ItemDetailUiState
    data class Success(val metadataResponse: ItemMetadataResponse, val viewsResponse: ItemViewsResponse?) : ItemDetailUiState
    data class Error(val message: String) : ItemDetailUiState
}

sealed interface WaybackUiState {
    object Idle : WaybackUiState
    object Loading : WaybackUiState
    data class Success(val waybackResponse: WaybackResponse) : WaybackUiState
    data class Error(val message: String) : WaybackUiState
}

class MainViewModel(
    private val repository: InternetArchiveRepository = InternetArchiveRepository()
) : ViewModel() {

    private val _searchState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    private val _itemDetailState = MutableStateFlow<ItemDetailUiState>(ItemDetailUiState.Idle)
    val itemDetailState: StateFlow<ItemDetailUiState> = _itemDetailState.asStateFlow()

    private val _waybackState = MutableStateFlow<WaybackUiState>(WaybackUiState.Idle)
    val waybackState: StateFlow<WaybackUiState> = _waybackState.asStateFlow()

    private var currentRawQuery: String = ""
    private var currentMediatype: String? = null
    private var currentSortOrder: String? = "downloads desc"
    private var currentPage: Int = 1
    private var isLoadingPage: Boolean = false
    private var isEndReached: Boolean = false
    private val currentItemList = mutableListOf<ArchiveItemDoc>()

    fun search(
        query: String,
        mediatypeFilter: String? = null,
        sortOrder: String? = currentSortOrder,
        isRefresh: Boolean = false
    ) {
        currentRawQuery = query
        currentMediatype = mediatypeFilter
        currentSortOrder = sortOrder
        currentPage = 1
        isEndReached = false
        currentItemList.clear()

        val searchQuery = buildSearchQuery(query, mediatypeFilter)

        viewModelScope.launch {
            if (!isRefresh) {
                _searchState.value = SearchUiState.Loading
            }
            isLoadingPage = true

            repository.searchItems(searchQuery, page = currentPage, sort = sortOrder).fold(
                onSuccess = { items ->
                    isLoadingPage = false
                    currentItemList.addAll(items)
                    if (items.size < 50) {
                        isEndReached = true
                    }
                    _searchState.value = SearchUiState.Success(currentItemList.toList(), isRefreshing = false)
                },
                onFailure = { error ->
                    isLoadingPage = false
                    _searchState.value = SearchUiState.Error(error.localizedMessage ?: "Search failed")
                }
            )
        }
    }

    fun setSortOrder(sortOrder: String) {
        if (currentSortOrder != sortOrder) {
            currentSortOrder = sortOrder
            if (currentRawQuery.isNotBlank()) {
                search(currentRawQuery, currentMediatype, sortOrder = sortOrder)
            }
        }
    }

    fun loadNextPage() {
        if (isLoadingPage || isEndReached || currentRawQuery.isBlank()) return

        currentPage++
        isLoadingPage = true
        val searchQuery = buildSearchQuery(currentRawQuery, currentMediatype)

        viewModelScope.launch {
            repository.searchItems(searchQuery, page = currentPage, sort = currentSortOrder).fold(
                onSuccess = { items ->
                    isLoadingPage = false
                    if (items.isEmpty()) {
                        isEndReached = true
                    } else {
                        currentItemList.addAll(items)
                        _searchState.value = SearchUiState.Success(currentItemList.toList())
                    }
                },
                onFailure = {
                    isLoadingPage = false
                    // Keep current items on page fetch error
                }
            )
        }
    }

    fun clearSearchError() {
        if (_searchState.value is SearchUiState.Error) {
            _searchState.value = SearchUiState.Idle
        }
    }

    fun refresh() {
        if (currentRawQuery.isNotBlank()) {
            search(currentRawQuery, currentMediatype, sortOrder = currentSortOrder, isRefresh = true)
        }
    }

    fun loadItemDetail(identifier: String) {
        viewModelScope.launch {
            _itemDetailState.value = ItemDetailUiState.Loading
            val metadataResult = repository.getItemMetadata(identifier)
            val viewsResult = repository.getItemViews(identifier)

            metadataResult.fold(
                onSuccess = { metadata ->
                    val views = viewsResult.getOrNull()
                    _itemDetailState.value = ItemDetailUiState.Success(metadata, views)
                },
                onFailure = { error ->
                    _itemDetailState.value = ItemDetailUiState.Error(error.localizedMessage ?: "Failed to load item details")
                }
            )
        }
    }

    fun checkWaybackUrl(url: String) {
        viewModelScope.launch {
            _waybackState.value = WaybackUiState.Loading
            repository.getWaybackAvailability(url).fold(
                onSuccess = { wayback ->
                    _waybackState.value = WaybackUiState.Success(wayback)
                },
                onFailure = { error ->
                    _waybackState.value = WaybackUiState.Error(error.localizedMessage ?: "Wayback lookup failed")
                }
            )
        }
    }

    fun savePageToWayback(url: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            repository.savePageNow(url).fold(
                onSuccess = {
                    onResult(true, null)
                },
                onFailure = { error ->
                    onResult(false, error.localizedMessage)
                }
            )
        }
    }

    private fun buildSearchQuery(query: String, mediatypeFilter: String?): String {
        return if (!mediatypeFilter.isNullOrBlank()) {
            "($query) AND mediatype:($mediatypeFilter)"
        } else {
            query
        }
    }
}
