package com.dicoding.dstoryapp.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.dicoding.dstoryapp.adapter.LoadingStateAdapter
import com.dicoding.dstoryapp.adapter.StoryAdapter
import com.dicoding.dstoryapp.data.local.StorySession
import com.dicoding.dstoryapp.data.remote.response.LoginResult
import com.dicoding.dstoryapp.databinding.ActivityMainBinding
import com.dicoding.dstoryapp.ui.addStory.AddStoryActivity
import com.dicoding.dstoryapp.ui.maps.MapsActivity
import com.dicoding.dstoryapp.ui.welcome.WelcomeActivity
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private var _binding: ActivityMainBinding? = null
    private val binding get() = _binding!!
    private lateinit var pref: StorySession

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()
        binding.progressBar.visibility = View.GONE

        val factory: MainViewModelFactory = MainViewModelFactory.getInstance(this)
        val viewModel: MainViewModel by viewModels {
            factory
        }

        pref = StorySession(this)
        val user: LoginResult = pref.getToken()

        val storyAdapter = StoryAdapter()
        binding.apply {
            rvStory.adapter = storyAdapter.withLoadStateFooter(
                footer = LoadingStateAdapter {
                    storyAdapter.retry()
                }
            )
            rvStory.layoutManager = LinearLayoutManager(this@MainActivity)

            // Mengatur tombol untuk menambahkan cerita
            btnAddStory.setOnClickListener {
                val intent = Intent(this@MainActivity, AddStoryActivity::class.java)
                startActivity(intent)
            }

            // Mengatur tombol untuk pergi ke MapsActivity
            btnMaps.setOnClickListener {
                val intent = Intent(this@MainActivity, MapsActivity::class.java)
                startActivity(intent)
            }

            // Menambahkan logika untuk tombol logout dengan dialog konfirmasi
            btnLogout.setOnClickListener {
                showLogoutDialog()
            }
        }

        // Check if the token is available before making the API call
        if (!user.token.isNullOrEmpty()) {
            viewModel.getStory("Bearer ${user.token}").observe(this) {
                storyAdapter.submitData(lifecycle, it)
            }
        } else {
            // Handle the case when the token is not available, maybe redirect to login
            val intent = Intent(this@MainActivity, WelcomeActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun showLogoutDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setMessage("Apakah Anda ingin keluar dari aplikasi?")
            .setCancelable(false) // Prevent canceling by touching outside
            .setPositiveButton("Iya") { _, _ ->
                logout()
            }
            .setNegativeButton("Tidak") { dialog, _ ->
                dialog.dismiss()  // Menutup dialog tanpa logout
            }

        val alert = builder.create()
        alert.show()
    }

    private fun logout() {
        // Logika untuk logout
        lifecycleScope.launch {
            // Menghapus data session user
            pref.getUser(LoginResult(name = null, token = null, isLogin = false))

            // Pindah ke WelcomeActivity
            val intent = Intent(this@MainActivity, WelcomeActivity::class.java)
            startActivity(intent)
            finish()  // Menutup MainActivity
        }
    }
}