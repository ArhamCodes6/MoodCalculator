package com.moodcalculator

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.moodcalculator.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Start bounce + fade animation on the emoji and title
        val bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce_in)
        val fadeAnim   = AnimationUtils.loadAnimation(this, R.anim.fade_in_slow)

        binding.tvSplashEmoji.startAnimation(bounceAnim)
        binding.tvSplashTitle.startAnimation(fadeAnim)
        binding.tvSplashSubtitle.startAnimation(fadeAnim)

        // Navigate to MainActivity after 2 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 2000)
    }
}