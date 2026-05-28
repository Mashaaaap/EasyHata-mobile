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

    private fun loadFavorites() {
        viewModelScope.launch {
            repository.getFavorites()
                .onSuccess { _favorites.value = it }
        }
    }
}