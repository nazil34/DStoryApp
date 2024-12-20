package com.dicoding.dstoryapp.ui.auth.login

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.dicoding.dstoryapp.R
import com.dicoding.dstoryapp.data.Result
import com.dicoding.dstoryapp.databinding.ActivityLoginBinding
import com.dicoding.dstoryapp.ui.main.MainActivity
import com.dicoding.dstoryapp.utils.ViewModelFactory

class LoginActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLoginBinding
    private val loginViemModel: LoginViewModel by viewModels { 
        ViewModelFactory.getInstance(this)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()

        playAnimation()
        binding.progressBar.visibility = View.GONE

        binding.loginButton.setOnClickListener{
            val email = binding.emailEditText.text.toString().trim()
            val password = binding.passwordEditText.text.toString().trim()
            checkInputForm(email, password)
        }

        loginViemModel.getSession().observe(this) {session->
            if(session) {
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
                finish()
            }

        }
       
    }

    private fun checkInputForm(email: String, password: String) {
        when{
            email.isEmpty() -> binding.emailEditText.error = getString(R.string.field_ini_wajib_diisi)
            password.isEmpty() -> binding.passwordEditText.error = getString(R.string.field_ini_wajib_diisi)
            requireValidInput() -> Toast.makeText(this,
                getString(R.string.input_tidak_valid), Toast.LENGTH_SHORT).show()
            else -> {
                binding.progressBar.visibility = View.VISIBLE
                loginViemModel.sendLoginForm(email, password).observe(this){ result ->
                    when(result){
                        is Result.Loading -> binding.progressBar.visibility = View.VISIBLE
                        is Result.Success -> {
                            binding.progressBar.visibility = View.GONE
                            loginViemModel.login(result.data.loginResult?.token!!)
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

    private fun requireValidInput(): Boolean {
        return binding.emailEditText.error != null || binding.passwordEditText.error != null
    }

    private fun playAnimation() {
        ObjectAnimator.ofFloat(binding.imageView, View.TRANSLATION_X, -30f, 30f).apply {
            duration = 6000
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }.start()

        val title = ObjectAnimator.ofFloat(binding.titleTextView, View.ALPHA, 1f).setDuration(100)
        val message =
            ObjectAnimator.ofFloat(binding.messageTextView, View.ALPHA, 1f).setDuration(100)
        val emailTextView =
            ObjectAnimator.ofFloat(binding.emailTextView, View.ALPHA, 1f).setDuration(100)
        val emailEditTextLayout =
            ObjectAnimator.ofFloat(binding.emailEditTextLayout, View.ALPHA, 1f).setDuration(100)
        val passwordTextView =
            ObjectAnimator.ofFloat(binding.passwordTextView, View.ALPHA, 1f).setDuration(100)
        val passwordEditTextLayout =
            ObjectAnimator.ofFloat(binding.passwordEditTextLayout, View.ALPHA, 1f).setDuration(100)
        val login = ObjectAnimator.ofFloat(binding.loginButton, View.ALPHA, 1f).setDuration(100)

        AnimatorSet().apply {
            playSequentially(
                title,
                message,
                emailTextView,
                emailEditTextLayout,
                passwordTextView,
                passwordEditTextLayout,
                login
            )
            startDelay = 100
        }.start()
    }
}
