package com.example.easyhata.ui.listings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.easyhata.databinding.FragmentFilterBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class FilterBottomSheet : BottomSheetDialogFragment() {

    private var _binding: FragmentFilterBinding? = null
    private val binding get() = _binding!!

    var onFiltersApplied: ((city: String?, minPrice: Double?, maxPrice: Double?, rooms: Int?) -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFilterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnApply.setOnClickListener {
            val city = binding.etCity.text.toString().takeIf { it.isNotEmpty() }
            val minPrice = binding.etPriceFrom.text.toString().toDoubleOrNull()
            val maxPrice = binding.etPriceTo.text.toString().toDoubleOrNull()
            val rooms = binding.etRooms.text.toString().toIntOrNull()

            onFiltersApplied?.invoke(city, minPrice, maxPrice, rooms)
            dismiss()
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}