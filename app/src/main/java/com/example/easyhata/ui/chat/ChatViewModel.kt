package com.example.easyhata.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.easyhata.data.repo.ChatRepository
import com.example.easyhata.util.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.getstream.chat.android.client.ChatClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.content.Context
import io.getstream.chat.android.offline.plugin.factory.StreamOfflinePluginFactory

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val sessionManager: SessionManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _chatState = MutableStateFlow<ChatUiState>(ChatUiState.Loading)
    val chatState: StateFlow<ChatUiState> = _chatState

    fun initChat() {
        viewModelScope.launch {
            chatRepository.getChatToken()
                .onSuccess { response ->
                    val offlinePluginFactory = StreamOfflinePluginFactory(
                        appContext = context
                    )
                    val statePluginFactory = io.getstream.chat.android.state.plugin.factory.StreamStatePluginFactory(
                        config = io.getstream.chat.android.state.plugin.config.StatePluginConfig(),
                        appContext = context
                    )

                    val client = ChatClient.Builder(response.apiKey, context)
                        .withPlugins(offlinePluginFactory, statePluginFactory)
                        .build()

                    val user = io.getstream.chat.android.models.User(
                        id = sessionManager.getUserId() ?: ""
                    )

                    client.connectUser(user, response.token).enqueue { result: io.getstream.result.Result<*> ->
                        if (result.isSuccess) {
                            _chatState.value = ChatUiState.Ready(
                                token = response.token,
                                apiKey = response.apiKey,
                                userId = sessionManager.getUserId() ?: ""
                            )
                        } else {
                            _chatState.value = ChatUiState.Error("Stream connection failed")
                        }
                    }
                }
                .onFailure {
                    _chatState.value = ChatUiState.Error(it.message ?: "Помилка")
                }
        }
    }
}

sealed class ChatUiState {
    object Loading : ChatUiState()
    data class Ready(val token: String, val apiKey: String, val userId: String) : ChatUiState()
    data class Error(val message: String) : ChatUiState()
}