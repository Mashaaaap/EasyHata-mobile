package com.example.easyhata.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.easyhata.R
import com.example.easyhata.databinding.FragmentAgeCheckBinding
import com.example.easyhata.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@AndroidEntryPoint
class AgeCheckFragment : Fragment() {

    private var _binding: FragmentAgeCheckBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAgeCheckBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnContinue.setOnClickListener {
            val dateStr = binding.etDateOfBirth.text.toString()
            if (dateStr.isEmpty()) {
                binding.tvAgeError.text = "Please enter your date of birth"
                binding.tvAgeError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            try {
                val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
                val birthDate = LocalDate.parse(dateStr, formatter)
                val age = Period.between(birthDate, LocalDate.now()).years

                if (age < 14) {
                    binding.tvAgeError.text = "Sorry, you are too young 😔"
                    binding.tvAgeError.visibility = View.VISIBLE
                } else {
                    binding.tvAgeError.visibility = View.GONE
                    val isoFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                    sessionManager.saveDateOfBirth(birthDate.format(isoFormatter))
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, RegisterFragment())
                        .addToBackStack(null)
                        .commit()
                }
            } catch (e: Exception) {
                binding.tvAgeError.text = "Please enter date in format: dd/MM/yyyy"
                binding.tvAgeError.visibility = View.VISIBLE
            }
        }

        binding.tvHaveAccount.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, LoginFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}