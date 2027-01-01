
package com.nelasari.UI

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.nelasari.R
import com.nelasari.data.local.TokenManager
import com.nelasari.data.remote.RefreshRequest
import com.nelasari.data.remote.RetrofitClient
import kotlinx.coroutines.launch

class SplashScreen : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash_screen)

        checkSession()
    }

    private fun checkSession() {
        lifecycleScope.launch {

            val tokenManager = TokenManager(this@SplashScreen)

            val accessToken = tokenManager.getAccessToken()
            val refreshToken = tokenManager.getRefreshToken()

            // Belum ada token, arahkan ke Login
            if (accessToken == null || refreshToken == null) {
                openLogin()
                return@launch
            }

            try {
                // 1. Periksa access token
                val response = RetrofitClient.authApi.getCurrentUser(
                    "Bearer $accessToken"
                )

                if (response.isSuccessful) {
                    openMain()
                    return@launch
                }

                // 2. Jika access token kedaluwarsa, coba refresh
                if (response.code() == 401) {

                    val refreshResponse =
                        RetrofitClient.authApi.refreshToken(
                            RefreshRequest(refreshToken)
                        )

                    if (refreshResponse.isSuccessful) {

                        val newTokens = refreshResponse.body()?.token

                        if (newTokens != null) {
                            // 3. Simpan token baru
                            tokenManager.saveTokens(
                                accessToken = newTokens.access_token,
                                refreshToken = newTokens.refresh_token
                            )

                            openMain()
                        } else {
                            tokenManager.clearTokens()
                            openLogin()
                        }

                    } else {
                        // Refresh token tidak valid atau kedaluwarsa
                        tokenManager.clearTokens()
                        openLogin()
                    }

                } else {
                    openLogin()
                }

            } catch (e: Exception) {
                // Jangan hapus token jika hanya terjadi masalah koneksi
                Toast.makeText(
                    this@SplashScreen,
                    "Tidak dapat terhubung ke server: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

                openLogin()
            }
        }
    }

    private fun openMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun openLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}
