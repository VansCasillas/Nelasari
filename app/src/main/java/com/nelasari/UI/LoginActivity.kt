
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
import com.nelasari.data.local.TokenManager

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnGoogleLogin = findViewById<LinearLayout>(R.id.btnGoogleLogin)
        val tvGoToRegister = findViewById<TextView>(R.id.tvGoToRegister)

        btnLogin.setOnClickListener {
            val email = etUsername.text.toString().trim()
            val password = etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    this,
                    "Email dan password wajib diisi",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // Login email akan kita hubungkan dengan API.
        }

        btnGoogleLogin.setOnClickListener {
            handleGoogleLogin()
        }

        tvGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun handleGoogleLogin() {
        lifecycleScope.launch {
            try {
                val manager = GoogleAuthManager(this@LoginActivity)
                val idToken = manager.getGoogleIdToken()

                val response = RetrofitClient.authApi.googleLogin(
                    GoogleLoginRequest(idToken)
                )

                if (response.isSuccessful) {
                    val result = response.body()

                    if (result != null) {

                        // 1. Simpan token
                        val tokenManager = TokenManager(this@LoginActivity)

                        tokenManager.saveTokens(
                            accessToken = result.token.access_token,
                            refreshToken = result.token.refresh_token
                        )

                        // 2. Periksa apakah token berhasil disimpan
                        val savedAccessToken = tokenManager.getAccessToken()
                        val savedRefreshToken = tokenManager.getRefreshToken()

                        if (savedAccessToken != null && savedRefreshToken != null) {
                            Toast.makeText(
                                this@LoginActivity,
                                "Access dan Refresh Token berhasil disimpan",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                this@LoginActivity,
                                "Token gagal disimpan",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                        // 3. Pindah ke MainActivity
                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                } else {
                    Toast.makeText(
                        this@LoginActivity,
                        "Login gagal: ${response.errorBody()?.string()}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@LoginActivity,
                    "Google Login gagal: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
