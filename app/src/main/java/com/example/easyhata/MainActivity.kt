package com.example.easyhata

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.easyhata.databinding.ActivityMainBinding
import com.example.easyhata.ui.listings.ListingsFragment
import com.example.easyhata.ui.auth.LoginFragment
import dagger.hilt.android.AndroidEntryPoint
import com.example.easyhata.util.SessionManager
import javax.inject.Inject
import com.example.easyhata.ui.favorites.FavoritesFragment
import com.example.easyhata.ui.profile.ProfileFragment
import com.example.easyhata.ui.chat.ChatFragment

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ListingsFragment())
                .commit()
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_listings -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, ListingsFragment())
                        .commit()
                    true
                }
                R.id.nav_favorites -> {
                    if (sessionManager.isLoggedIn()) {
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, FavoritesFragment())
                            .commit()
                    } else {
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, LoginFragment())
                            .addToBackStack(null)
                            .commit()
                    }
                    true
                }
                R.id.nav_profile -> {
                    if (sessionManager.isLoggedIn()) {
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, ProfileFragment())
                            .commit()
                    } else {
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, LoginFragment())
                            .addToBackStack(null)
                            .commit()
                    }
                    true
                }
                R.id.nav_chat -> {
                    if (sessionManager.isLoggedIn()) {
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, ChatFragment())
                            .commit()
                    } else {
                        supportFragmentManager.beginTransaction()
                            .replace(R.id.fragmentContainer, LoginFragment())
                            .addToBackStack(null)
                            .commit()
                    }
                    true
                }
                else -> false
            }
        }
    }
}