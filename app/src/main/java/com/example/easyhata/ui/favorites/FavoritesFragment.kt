package com.example.easyhata.ui.favorites

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.easyhata.databinding.FragmentFavoritesBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import com.example.easyhata.ui.detail.DetailFragment
import com.example.easyhata.R

@AndroidEntryPoint
class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FavoritesViewModel by viewModels()
    private lateinit var adapter: FavoritesAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        try {
            super.onViewCreated(view, savedInstanceState)

            adapter = FavoritesAdapter(
                onClick = { listing ->
                    try {
                        parentFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, DetailFragment.newInstance(listing.id))
                            .addToBackStack(null)
                            .commit()
                    } catch (e: Exception) {
                        android.util.Log.e("FavoritesFragment", "Error navigating to detail", e)
                    }
                },
                onFavoriteClick = { listing ->
                    try {
                        viewModel.toggleFavorite(listing)
                    } catch (e: Exception) {
                        android.util.Log.e("FavoritesFragment", "Error toggling favorite", e)
                    }
                }
            )
            binding.rvFavorites.layoutManager = LinearLayoutManager(requireContext())
            binding.rvFavorites.adapter = adapter

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    viewModel.favorites.collect { listings ->
                        adapter.submitList(listings)
                    }
                } catch (e: Exception) {
                    android.util.Log.e("FavoritesFragment", "Error collecting favorites", e)
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("FavoritesFragment", "Error in onViewCreated", e)
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            viewModel.loadFavorites()
        } catch (e: Exception) {
            android.util.Log.e("FavoritesFragment", "Error in onResume", e)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}