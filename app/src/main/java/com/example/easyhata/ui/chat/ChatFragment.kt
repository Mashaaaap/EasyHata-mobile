package com.example.easyhata.ui.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.easyhata.R
import com.example.easyhata.databinding.FragmentChatListBinding
import io.getstream.chat.android.client.ChatClient
import io.getstream.chat.android.models.Filters
import io.getstream.chat.android.models.querysort.QuerySortByField
import io.getstream.chat.android.ui.viewmodel.channels.ChannelListViewModel
import io.getstream.chat.android.ui.viewmodel.channels.ChannelListViewModelFactory
import io.getstream.chat.android.ui.viewmodel.channels.bindView
import dagger.hilt.android.AndroidEntryPoint
import io.getstream.chat.android.models.Channel
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ChatFragment : Fragment() {

    private var _binding: FragmentChatListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ChatViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.chatState.collect { state ->
                when (state) {
                    is ChatUiState.Ready -> initChannelList(state)
                    is ChatUiState.Error -> Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                    else -> {}
                }
            }
        }

        viewModel.initChat()
    }

    private fun initChannelList(state: ChatUiState.Ready) {
        val client = ChatClient.instance()

        val filter = Filters.and(
            Filters.eq("type", "messaging"),
            Filters.`in`("members", listOf(state.userId))
        )

        val sort = QuerySortByField.descByName<Channel>("last_message_at")

        val channelListViewModel: ChannelListViewModel by viewModels {
            ChannelListViewModelFactory(filter, sort)
        }

        channelListViewModel.bindView(binding.channelListView, viewLifecycleOwner)

        binding.channelListView.setChannelItemClickListener { channel ->
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ChatMessagesFragment.newInstance(
                    cid = channel.cid,
                    ownerId = ""
                ))
                .addToBackStack(null)
                .commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}