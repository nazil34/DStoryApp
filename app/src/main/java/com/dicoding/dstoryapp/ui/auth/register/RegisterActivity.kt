package com.dicoding.dstoryapp.ui.auth.register

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.dicoding.dstoryapp.R
import com.dicoding.dstoryapp.data.Result
import com.dicoding.dstoryapp.databinding.ActivityRegisterBinding
import com.dicoding.dstoryapp.ui.auth.login.LoginActivity
import com.dicoding.dstoryapp.utils.ViewModelFactory

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val registerViewModel: RegisterViewModel by viewModels {
        ViewModelFactory.getInstance(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()
        playAnimation()
        binding.progressBar.visibility = View.GONE


        binding.signupButton.setOnClickListener {
            val name = binding.nameEditText.text.toString().trim()
            val email = binding.emailEditText.text.toString().trim()
            val password = binding.passwordEditText.text.toString().trim()

            checkInputForm(name, email, password)
        }
    }

    private fun requiredValidInput(): Boolean {
        return binding.nameEditText.error != null ||
                binding.emailEditText.error != null ||
                binding.passwordEditText.error != null
    }

    private fun checkInputForm(name: String, email: String, password: String) {
        when {
            name.isEmpty() -> binding.nameEditText.error = "Field ini wajib diisi"
            email.isEmpty() -> binding.emailEditText.error = "Field ini wajib diisi"
            password.isEmpty() -> binding.passwordEditText.error = "Field ini wajib diisi"
            password.length < 8 -> binding.passwordEditText.error = "Password minimal 8 karakter"
            requiredValidInput() -> Toast.makeText(
                this,
                "Input tidak valid",
                Toast.LENGTH_SHORT
            ).show()

            else -> {
                binding.progressBar.visibility = View.VISIBLE
                registerViewModel.sendRegisterForm(name, email, password)
                    .observe(this) { result ->
                        when (result) {
                            is Result.Loading -> {
                                binding.progressBar.visibility = View.VISIBLE
                            }
                            is Result.Success -> {
                                binding.progressBar.visibility = View.GONE
                                showSuccessDialog(email) // Tampilkan dialog jika berhasil
                            }
                            is Result.Error -> {
                                binding.progressBar.visibility = View.GONE
                                Toast.makeText(this, result.error, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
            }
        }

    }

    private fun showSuccessDialog(email: String) {
        AlertDialog.Builder(this).apply {
            setTitle(getString(R.string.berhasil))
            setMessage(getString(R.string.akun_dengan_email_berhasil_dibuat_yuk_login_dulu, email))
            setPositiveButton("Login") { _, _ ->
                val intent = Intent(this@RegisterActivity, LoginActivity::class.java)
                startActivity(intent)
                finish()
            }
            create()
            show()
        }
    }

    private fun playAnimation() {
        ObjectAnimator.ofFloat(binding.imageView, View.TRANSLATION_X, -30f, 30f).apply {
            duration = 6000
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }.start()

        val title = ObjectAnimator.ofFloat(binding.titleTextView, View.ALPHA, 1f).setDuration(100)
        val nameTextView =
            ObjectAnimator.ofFloat(binding.nameTextView, View.ALPHA, 1f).setDuration(100)
        val nameEditTextLayout =
            ObjectAnimator.ofFloat(binding.nameEditTextLayout, View.ALPHA, 1f).setDuration(100)
        val emailTextView =
            ObjectAnimator.ofFloat(binding.emailTextView, View.ALPHA, 1f).setDuration(100)
        val emailEditTextLayout =
            ObjectAnimator.ofFloat(binding.emailEditTextLayout, View.ALPHA, 1f).setDuration(100)
        val passwordTextView =
            ObjectAnimator.ofFloat(binding.passwordTextView, View.ALPHA, 1f).setDuration(100)
        val passwordEditTextLayout =
            ObjectAnimator.ofFloat(binding.passwordEditTextLayout, View.ALPHA, 1f).setDuration(100)
        val signup = ObjectAnimator.ofFloat(binding.signupButton, View.ALPHA, 1f).setDuration(100)


        AnimatorSet().apply {
            playSequentially(
                title,
                nameTextView,
                nameEditTextLayout,
                emailTextView,
                emailEditTextLayout,
                passwordTextView,
                passwordEditTextLayout,
                signup
            )
            startDelay = 100
        }.start()
    }
}