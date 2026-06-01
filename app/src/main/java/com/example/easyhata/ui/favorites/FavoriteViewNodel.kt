package com.example.easyhata.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.easyhata.data.model.Listing
import com.example.easyhata.data.repo.ListingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: ListingRepository
) : ViewModel() {

    private val _favorites = MutableStateFlow<List<Listing>>(emptyList())
    val favorites: StateFlow<List<Listing>> = _favorites

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch {
            repository.getFavorites()
                .onSuccess { list ->
                    try {
                        _favorites.value = list.filterNotNull().map { it.copy(isFavorite = true) }
                    } catch (e: Exception) {
                        android.util.Log.e("FavoritesViewModel", "Error mapping favorites", e)
                        _favorites.value = emptyList()
                    }
                }
                .onFailure { e ->
                    android.util.Log.e("FavoritesViewModel", "Error loading favorites", e)
                    _favorites.value = emptyList()
                }
        }
    }

    fun toggleFavorite(listing: Listing) {
        viewModelScope.launch {
            try {
                val isFav = listing.isFavorite
                val result = if (isFav) {
                    repository.removeFavorite(listing.id)
                } else {
                    repository.addFavorite(listing.id)
                }

                result.onSuccess {
                    if (isFav) {
                        _favorites.value = _favorites.value.filter { it.id != listing.id }
                    } else {
                        _favorites.value = _favorites.value + listing.copy(isFavorite = true)
                    }
                }.onFailure { e ->
                    android.util.Log.e("FavoritesViewModel", "Error toggling favorite", e)
                }
            } catch (e: Exception) {
                android.util.Log.e("FavoritesViewModel", "Error in toggleFavorite", e)
            }
        }
    }
}