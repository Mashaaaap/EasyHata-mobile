package com.example.easyhata.ui.listings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.easyhata.databinding.FragmentListingBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import com.example.easyhata.ui.detail.DetailFragment
import com.example.easyhata.R
import com.example.easyhata.util.SessionManager
import javax.inject.Inject

@AndroidEntryPoint
class ListingsFragment : Fragment() {

    @Inject
    lateinit var sessionManager: SessionManager

    private var _binding: FragmentListingBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ListingsViewModel by viewModels()
    private lateinit var adapter: ListingsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeListings()

        binding.btnFilter.setOnClickListener {
            val bottomSheet = FilterBottomSheet()
            bottomSheet.onFiltersApplied = { city, minPrice, maxPrice, rooms ->
                viewModel.loadListings(city, null, minPrice, maxPrice, rooms)
            }
            bottomSheet.show(parentFragmentManager, "filters")
        }
    }

    private fun setupRecyclerView() {
        adapter = ListingsAdapter(
            onClick = { listing ->
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, DetailFragment.newInstance(listing.id))
                    .addToBackStack(null)
                    .commit()
            },
            onFavoriteClick = { listing ->
                if (sessionManager.isLoggedIn()) {
                    viewModel.toggleFavorite(listing)
                } else {
                    Toast.makeText(requireContext(), "Увійдіть, щоб додавати в обране", Toast.LENGTH_SHORT).show()
                }
            }
        )
        binding.rvListings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvListings.adapter = adapter
    }

    private fun observeListings() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                when (state) {
                    is ListingsUiState.Loading -> {
                        // показати прогрес
                    }
                    is ListingsUiState.Success -> {
                        adapter.submitList(state.listings)
                    }
                    is ListingsUiState.Error -> {
                        Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadListings()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}