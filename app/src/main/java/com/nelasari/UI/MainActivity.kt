package com.nelasari.UI

import android.os.Bundle
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.nelasari.R
import com.nelasari.UI.fragment.BerandaFragment
import com.nelasari.UI.fragment.ProfilFragment
import com.nelasari.UI.fragment.RiwayatFragment
import com.nelasari.UI.fragment.SaranAiFragment
import com.nelasari.UI.fragment.ScanFragment

class MainActivity : AppCompatActivity() {

    private var currentTabIndex = 0

    private lateinit var tvDashboardTitle: TextView
    private lateinit var navBeranda: View
    private lateinit var navRiwayat: View
    private lateinit var navScan: View
    private lateinit var navSaranAi: View
    private lateinit var navProfil: View

    private val navItems by lazy {
        listOf(navBeranda, navRiwayat, navScan, navSaranAi, navProfil)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initViews()
        setupListeners()

        // Set initial fragment (Beranda) without animation
        if (savedInstanceState == null) {
            setTabSelected(0, animate = false)
        }
    }

    private fun initViews() {
        tvDashboardTitle = findViewById(R.id.tvDashboardTitle)
        navBeranda = findViewById(R.id.navBeranda)
        navRiwayat = findViewById(R.id.navRiwayat)
        navScan = findViewById(R.id.navScan)
        navSaranAi = findViewById(R.id.navSaranAi)
        navProfil = findViewById(R.id.navProfil)
    }

    private fun setupListeners() {
        navBeranda.setOnClickListener { navigateToTab(0) }
        navRiwayat.setOnClickListener { navigateToTab(1) }
        navScan.setOnClickListener { navigateToTab(2) }
        navSaranAi.setOnClickListener { navigateToTab(3) }
        navProfil.setOnClickListener { navigateToTab(4) }
    }

    private fun navigateToTab(targetIndex: Int) {
        if (targetIndex == currentTabIndex) return

        val targetView = navItems[targetIndex]
        animateClick(targetView)

        setTabSelected(targetIndex, animate = true)
    }

    private fun setTabSelected(index: Int, animate: Boolean) {
        val previousIndex = currentTabIndex
        currentTabIndex = index

        // Instantiate corresponding Fragment
        val fragment: Fragment = when (index) {
            0 -> BerandaFragment()
            1 -> RiwayatFragment()
            2 -> ScanFragment()
            3 -> SaranAiFragment()
            4 -> ProfilFragment()
            else -> BerandaFragment()
        }

        val titleText = when (index) {
            0 -> getString(R.string.beranda)
            1 -> getString(R.string.riwayat)
            2 -> getString(R.string.scan)
            3 -> getString(R.string.saran_ai)
            4 -> getString(R.string.profil)
            else -> getString(R.string.beranda)
        }

        // Animate Header Title transition
        if (animate) {
            tvDashboardTitle.animate()
                .alpha(0f)
                .setDuration(120)
                .withEndAction {
                    tvDashboardTitle.text = titleText
                    tvDashboardTitle.animate().alpha(1f).setDuration(150).start()
                }.start()
        } else {
            tvDashboardTitle.text = titleText
        }

        // Update Bottom Nav Visuals (Alpha and Scale)
        navItems.forEachIndexed { i, view ->
            val isActive = (i == index)
            val targetAlpha = if (isActive) 1.0f else 0.55f
            val targetScale = if (isActive) (if (i == 2) 1.12f else 1.08f) else 1.0f

            if (animate) {
                view.animate()
                    .alpha(targetAlpha)
                    .scaleX(targetScale)
                    .scaleY(targetScale)
                    .setDuration(200)
                    .start()
            } else {
                view.alpha = targetAlpha
                view.scaleX = targetScale
                view.scaleY = targetScale
            }
        }

        // Perform Fragment Transaction with Directional Animation
        val transaction = supportFragmentManager.beginTransaction()
        if (animate) {
            if (index > previousIndex) {
                transaction.setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left)
            } else {
                transaction.setCustomAnimations(R.anim.slide_in_left, R.anim.slide_out_right)
            }
        }
        transaction.replace(R.id.flContent, fragment)
        transaction.commit()
    }

    private fun animateClick(view: View) {
        view.animate()
            .scaleX(0.85f)
            .scaleY(0.85f)
            .setDuration(100)
            .withEndAction {
                view.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .setDuration(180)
                    .setInterpolator(OvershootInterpolator(2.5f))
                    .start()
            }.start()
    }
}