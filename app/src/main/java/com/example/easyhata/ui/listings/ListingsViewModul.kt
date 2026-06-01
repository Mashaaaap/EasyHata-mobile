package com.example.easyhata.ui.listings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.easyhata.data.model.Listing
import com.example.easyhata.data.repo.ListingRepository
import com.example.easyhata.util.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ListingsViewModel @Inject constructor(
    private val repository: ListingRepository,
    val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<ListingsUiState>(ListingsUiState.Loading)
    val uiState: StateFlow<ListingsUiState> = _uiState.asStateFlow()

    init {
        loadListings()
    }

    fun loadListings(
        city: String? = null,
        type: String? = null,
        minPrice: Double? = null,
        maxPrice: Double? = null,
        rooms: Int? = null
    ) {
        viewModelScope.launch {
            _uiState.value = ListingsUiState.Loading
            
            val propertiesResult = repository.getFilteredProperties(city, type, minPrice, maxPrice, rooms)
            val favoriteIds = if (sessionManager.isLoggedIn()) {
                repository.getFavorites().getOrNull()?.map { it.id }?.toSet() ?: emptySet()
            } else {
                emptySet()
            }

            propertiesResult
                .onSuccess { response ->
                    val updatedList = response.data.map { listing ->
                        listing.copy(isFavorite = favoriteIds.contains(listing.id))
                    }
                    _uiState.value = ListingsUiState.Success(updatedList)
                }
                .onFailure { _uiState.value = ListingsUiState.Error(it.message ?: "Помилка") }
        }
    }

    fun toggleFavorite(listing: Listing) {
        if (!sessionManager.isLoggedIn()) return

        viewModelScope.launch {
            val isFav = listing.isFavorite
            val result = if (isFav) {
                repository.removeFavorite(listing.id)
            } else {
                repository.addFavorite(listing.id)
            }

            result.onSuccess {
                val currentState = _uiState.value
                if (currentState is ListingsUiState.Success) {
                    val updatedList = currentState.listings.map { item ->
                        if (item.id == listing.id) {
                            item.copy(isFavorite = !isFav)
                        } else {
                            item
                        }
                    }
                    _uiState.value = ListingsUiState.Success(updatedList)
                }
            }
        }
    }
}

sealed class ListingsUiState {
    object Loading : ListingsUiState()
    data class Success(val listings: List<Listing>) : ListingsUiState()
    data class Error(val message: String) : ListingsUiState()
}