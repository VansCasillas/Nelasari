package com.nelasari.UI.fragment

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.nelasari.R
import com.nelasari.UI.LoginActivity
import com.nelasari.data.local.TokenManager
import com.nelasari.data.remote.RetrofitClient
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class ProfilFragment : Fragment() {

    private lateinit var tvProfileInitial: TextView
    private lateinit var etNamaLengkap: EditText
    private lateinit var etEmail: EditText
    private lateinit var etTanggalLahir: EditText
    private lateinit var cardRiwayatAlergi: View
    private lateinit var cardBatasNutrisi: View
    private lateinit var btnSimpanPerubahan: Button
    private lateinit var btnLogout: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profil, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvProfileInitial = view.findViewById(R.id.tvProfileInitial)
        etNamaLengkap = view.findViewById(R.id.etNamaLengkap)
        etEmail = view.findViewById(R.id.etEmail)
        etTanggalLahir = view.findViewById(R.id.etTanggalLahir)
        cardRiwayatAlergi = view.findViewById(R.id.cardRiwayatAlergi)
        cardBatasNutrisi = view.findViewById(R.id.cardBatasNutrisi)
        btnSimpanPerubahan = view.findViewById(R.id.btnSimpanPerubahan)
        btnLogout = view.findViewById(R.id.btnLogout)

        setupListeners()
        loadCurrentUser()
    }

    private fun setupListeners() {
        etNamaLengkap.doAfterTextChanged { text ->
            updateInitial(text?.toString())
        }

        etTanggalLahir.setOnClickListener {
            showDatePicker()
        }

        cardRiwayatAlergi.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Pengaturan Riwayat Alergi segera hadir",
                Toast.LENGTH_SHORT
            ).show()
        }

        cardBatasNutrisi.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Pengaturan Batas nutrisi harian segera hadir",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnSimpanPerubahan.setOnClickListener {
            val nama = etNamaLengkap.text.toString().trim()
            val email = etEmail.text.toString().trim()

            if (nama.isEmpty()) {
                etNamaLengkap.error = "Nama lengkap tidak boleh kosong"
                etNamaLengkap.requestFocus()
                return@setOnClickListener
            }

            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Format email tidak valid"
                etEmail.requestFocus()
                return@setOnClickListener
            }

            Toast.makeText(
                requireContext(),
                "Perubahan profil disimpan",
                Toast.LENGTH_SHORT
            ).show()
        }

        btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun updateInitial(name: String?) {
        val initial = name?.trim()?.firstOrNull()?.uppercaseChar()?.toString()
            ?: getString(R.string.default_profile_initial)
        tvProfileInitial.text = initial
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val currentText = etTanggalLahir.text.toString().trim()
        val parts = currentText.split("/")
        if (parts.size == 3) {
            val day = parts[0].toIntOrNull()
            val month = parts[1].toIntOrNull()
            val year = parts[2].toIntOrNull()
            if (day != null && month != null && year != null && month in 1..12) {
                calendar.set(year, month - 1, day)
            }
        }

        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val formatted = String.format(
                    Locale.getDefault(),
                    "%02d/%02d/%04d",
                    dayOfMonth,
                    month + 1,
                    year
                )
                etTanggalLahir.setText(formatted)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }.show()
    }

    private fun loadCurrentUser() {
        val tokenManager = TokenManager(requireContext())
        val accessToken = tokenManager.getAccessToken() ?: return

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.authApi.getCurrentUser("Bearer $accessToken")
                if (!isAdded) return@launch
                if (response.isSuccessful) {
                    val user = response.body() ?: return@launch
                    etNamaLengkap.setText(user.name)
                    etEmail.setText(user.email)
                    updateInitial(user.name)
                }
            } catch (_: Exception) {
                // Keep placeholder hints when offline or request fails
            }
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.logout_dialog_title)
            .setMessage(R.string.logout_dialog_message)
            .setNegativeButton(R.string.batal, null)
            .setPositiveButton(R.string.log_out) { _, _ ->
                TokenManager(requireContext()).clearTokens()
                val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
            }
            .show()
    }
}
