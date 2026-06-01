package com.example.easyhata.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.easyhata.data.model.Listing
import com.example.easyhata.data.repo.ListingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.easyhata.data.repo.ChatRepository
import javax.inject.Inject

@HiltViewModel
class DetailViewModul @Inject constructor(
    private val repository: ListingRepository,
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _listing = MutableStateFlow<Listing?>(null)
    val listing: StateFlow<Listing?> = _listing

    fun loadListing(id: String) {
        viewModelScope.launch {
            repository.getPropertyById(id)
                .onSuccess { _listing.value = it }
        }
    }

    suspend fun createChatChannel(targetUserId: Int, propertyId: Int?) {
        chatRepository.createChannel(targetUserId, propertyId)
    }
}