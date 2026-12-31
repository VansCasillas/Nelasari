package com.nelasari.UI

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.nelasari.R
import com.nelasari.auth.GoogleAuthManager
import com.nelasari.data.remote.GoogleLoginRequest
import com.nelasari.data.remote.RetrofitClient
import kotlinx.coroutines.launch
import com.nelasari.data.remote.RegisterRequest
import com.nelasari.data.local.TokenManager

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnGoogleLogin = findViewById<LinearLayout>(R.id.btnGoogleLogin)
        val tvGoToLogin = findViewById<TextView>(R.id.tvGoToLogin)

        btnRegister.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            when {
                username.isEmpty() -> {
                    etUsername.error = "Username wajib diisi"
                }

                email.isEmpty() -> {
                    etEmail.error = "Email wajib diisi"
                }

                password.isEmpty() -> {
                    etPassword.error = "Password wajib diisi"
                }

                password.length < 8 -> {
                    etPassword.error = "Password minimal 8 karakter"
                }

                else -> {
                    lifecycleScope.launch {
                        try {
                            val request = RegisterRequest(
                                name = username,
                                email = email,
                                password = password
                            )

                            val response = RetrofitClient.authApi.register(request)

                            if (response.isSuccessful) {
                                Toast.makeText(
                                    this@RegisterActivity,
                                    "Registrasi berhasil!",
                                    Toast.LENGTH_LONG
                                ).show()

                                startActivity(
                                    Intent(
                                        this@RegisterActivity,
                                        LoginActivity::class.java
                                    )
                                )

                                finish()

                            } else {
                                val errorMessage = response.errorBody()?.string()

                                Toast.makeText(
                                    this@RegisterActivity,
                                    "Registrasi gagal: $errorMessage",
                                    Toast.LENGTH_LONG
                                ).show()
                            }

                        } catch (e: Exception) {
                            Toast.makeText(
                                this@RegisterActivity,
                                "Koneksi gagal: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        }

        btnGoogleLogin.setOnClickListener {
            handleGoogleLogin()
        }

        tvGoToLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }


    private fun handleGoogleLogin() {
        lifecycleScope.launch {
            try {
                val manager = GoogleAuthManager(this@RegisterActivity)
                val idToken = manager.getGoogleIdToken()

                val response = RetrofitClient.authApi.googleLogin(
                    GoogleLoginRequest(idToken)
                )

                if (response.isSuccessful) {
                    val result = response.body()

                    if (result != null) {

                        // Simpan token
                        val tokenManager = TokenManager(this@RegisterActivity)

                        tokenManager.saveTokens(
                            accessToken = result.token.access_token,
                            refreshToken = result.token.refresh_token
                        )

                        Toast.makeText(
                            this@RegisterActivity,
                            "Login berhasil: ${result.user.name}",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Pindah ke MainActivity
                        val intent = Intent(
                            this@RegisterActivity,
                            MainActivity::class.java
                        )

                        startActivity(intent)
                        finish()
                    }
                } else {
                    Toast.makeText(
                        this@RegisterActivity,
                        "Google Login gagal: ${response.errorBody()?.string()}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@RegisterActivity,
                    "Google Login gagal: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

}