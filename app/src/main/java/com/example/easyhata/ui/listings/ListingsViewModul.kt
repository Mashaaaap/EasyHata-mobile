package com.example.easyhata.ui.listings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.easyhata.data.model.Listing
import com.example.easyhata.data.repo.ListingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ListingsViewModel @Inject constructor(
    private val repository: ListingRepository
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
            repository.getFilteredProperties(city, type, minPrice, maxPrice)
                .onSuccess { _uiState.value = ListingsUiState.Success(it.data) }
                .onFailure { _uiState.value = ListingsUiState.Error(it.message ?: "Помилка") }
        }
    }
}

sealed class ListingsUiState {
    object Loading : ListingsUiState()
    data class Success(val listings: List<Listing>) : ListingsUiState()
    data class Error(val message: String) : ListingsUiState()
}