package com.example.easyhata.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.easyhata.ui.detail.DetailViewModul
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.easyhata.databinding.FragmentDetailBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import com.example.easyhata.util.SessionManager
import javax.inject.Inject
import com.example.easyhata.R
import com.example.easyhata.ui.auth.LoginFragment
import com.example.easyhata.ui.chat.ChatMessagesFragment

@AndroidEntryPoint
class DetailFragment : Fragment() {

    @Inject
    lateinit var sessionManager: SessionManager

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DetailViewModul by viewModels()

    companion object {
        fun newInstance(id: String): DetailFragment {
            return DetailFragment().apply {
                arguments = Bundle().apply { putString("id", id) }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val id = arguments?.getString("id") ?: return
        viewModel.loadListing(id)

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.listing.collect { listing ->
                listing ?: return@collect
                binding.tvPrice.text = "${listing.price} ${listing.currency ?: "USD"}"
                binding.tvAddress.text = "${listing.street ?: ""}, ${listing.city ?: ""}"
                binding.tvDealType.text = listing.type ?: ""
                binding.tvRooms.text = "🛏 ${listing.countOfBedrooms ?: 0}"
                binding.tvBaths.text = "🚿 ${listing.countOfBathrooms ?: 0}"
                binding.tvArea.text = "📐 ${listing.areaSize} м²"
                binding.tvDescription.text = listing.description

                Glide.with(this@DetailFragment)
                    .load(listing.images?.firstOrNull())
                    .into(binding.ivPhoto)
            }
        }

        binding.btnContact.setOnClickListener {
            if (sessionManager.isLoggedIn()) {
                val ownerIdStr = viewModel.listing.value?.owner?.id?.toString() ?: return@setOnClickListener
                val ownerIdInt = viewModel.listing.value?.owner?.id ?: return@setOnClickListener
                val currentUserId = sessionManager.getUserId() ?: return@setOnClickListener
                val propertyIdStr = arguments?.getString("id") ?: return@setOnClickListener
                val propertyIdInt = propertyIdStr.toIntOrNull()

                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        viewModel.createChatChannel(ownerIdInt, propertyIdInt)
                        parentFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, ChatMessagesFragment.newInstance(
                                cid = "messaging:property-$propertyIdStr",
                                ownerId = ownerIdStr
                            ))
                            .addToBackStack(null)
                            .commit()
                    } catch (e: Exception) {
                        // Optionally handle failure
                    }
                }
            } else {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, LoginFragment())
                    .addToBackStack(null)
                    .commit()
            }
        }

        binding.btnDeal.setOnClickListener {
            if (sessionManager.isLoggedIn()) {
                // зробити заявку (пізніше)
            } else {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, LoginFragment())
                    .addToBackStack(null)
                    .commit()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}