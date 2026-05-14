package com.moodcalculator

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.moodcalculator.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    // ViewBinding — gives direct access to all XML views (no findViewById needed)
    private lateinit var binding: ActivityMainBinding

    // Currently selected values
    private var selectedWeather = "Sunny"
    private var selectedMusic = "Calm"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inflate the layout using ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSliderListeners()
        setupWeatherButtons()
        setupMusicButtons()
        setupCalculateButton()
        setupInfoButton()

        // Set default selections visually
        selectWeather("Sunny")
        selectMusic("Calm")
    }

    // ─── Slider Listeners ────────────────────────────────────────────────────

    private fun setupSliderListeners() {

        // Sleep quality slider — updates label dynamically as user drags
        binding.sliderSleep.addOnChangeListener { _, value, _ ->
            binding.tvSleepLabel.text = when {
                value < 30f -> "Poor 😫"
                value < 60f -> "Okay 😐"
                value < 80f -> "Good 🙂"
                else        -> "Great 😴✨"
            }
        }

        // Social interaction slider — updates label dynamically
        binding.sliderSocial.addOnChangeListener { _, value, _ ->
            binding.tvSocialLabel.text = when {
                value < 25f -> "Isolated 🧍"
                value < 55f -> "Low-key 🤝"
                value < 75f -> "Balanced 👥"
                else        -> "Overwhelmed 😵"
            }
        }
    }

    // ─── Weather Button Selection ─────────────────────────────────────────────

    private fun setupWeatherButtons() {
        binding.btnSunny.setOnClickListener  { selectWeather("Sunny")  }
        binding.btnCloudy.setOnClickListener { selectWeather("Cloudy") }
        binding.btnRainy.setOnClickListener  { selectWeather("Rainy")  }
    }

    private fun selectWeather(weather: String) {
        selectedWeather = weather

        // Reset all buttons to unselected style
        listOf(binding.btnSunny, binding.btnCloudy, binding.btnRainy).forEach {
            it.setBackgroundResource(R.drawable.bg_chip_unselected)
            it.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }

        // Highlight selected button
        val selected = when (weather) {
            "Sunny"  -> binding.btnSunny
            "Cloudy" -> binding.btnCloudy
            else     -> binding.btnRainy
        }
        selected.setBackgroundResource(R.drawable.bg_chip_selected)
        selected.setTextColor(ContextCompat.getColor(this, R.color.white))
    }

    // ─── Music Button Selection ───────────────────────────────────────────────

    private fun setupMusicButtons() {
        binding.btnNone.setOnClickListener      { selectMusic("None")      }
        binding.btnCalm.setOnClickListener      { selectMusic("Calm")      }
        binding.btnEnergetic.setOnClickListener { selectMusic("Energetic") }
    }

    private fun selectMusic(music: String) {
        selectedMusic = music

        // Reset all music buttons
        listOf(binding.btnNone, binding.btnCalm, binding.btnEnergetic).forEach {
            it.setBackgroundResource(R.drawable.bg_chip_unselected)
            it.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }

        // Highlight selected
        val selected = when (music) {
            "None"      -> binding.btnNone
            "Calm"      -> binding.btnCalm
            else        -> binding.btnEnergetic
        }
        selected.setBackgroundResource(R.drawable.bg_chip_selected_teal)
        selected.setTextColor(ContextCompat.getColor(this, R.color.white))
    }

    // ─── Calculate Button ─────────────────────────────────────────────────────

    private fun setupCalculateButton() {
        binding.btnCalculate.setOnClickListener {

            val sleep  = binding.sliderSleep.value
            val social = binding.sliderSocial.value
            val result = calculateMood(sleep, selectedWeather, social, selectedMusic)

            displayResult(result)
        }
    }

    // ─── Display Result ───────────────────────────────────────────────────────

    private fun displayResult(result: MoodResult) {
        // Update result card views
        binding.tvResultEmoji.text       = result.emoji
        binding.tvResultTitle.text       = result.title
        binding.tvResultDescription.text = result.description

        // Change card background color based on mood
        binding.cardResult.setCardBackgroundColor(
            ContextCompat.getColor(this, result.cardColorRes)
        )
        binding.tvResultTitle.setTextColor(
            ContextCompat.getColor(this, result.accentColorRes)
        )

        // Show result card with slide-up + fade animation
        binding.cardResult.visibility = View.VISIBLE
        val anim = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in)
        binding.cardResult.startAnimation(anim)

        // Scroll down so user sees the result
        binding.scrollView.post {
            binding.scrollView.smoothScrollTo(0, binding.cardResult.top)
        }
    }

    // ─── Info Button → Modal ──────────────────────────────────────────────────

    private fun setupInfoButton() {
        binding.btnInfo.setOnClickListener {
            val dialog = InfoBottomSheetDialog()
            dialog.show(supportFragmentManager, "InfoDialog")
        }
    }

    // ─── Mood Calculation Algorithm ───────────────────────────────────────────

    /**
     * Weighted scoring system across 3 dimensions:
     * - Energy Score:    sleep + music + balanced social
     * - Stress Score:    bad sleep + bad weather + extreme social
     * - Positivity Score: good sleep + sunny + balanced social + calm music
     *
     * These scores are then mapped to 8 possible mood outcomes.
     */
    private fun calculateMood(
        sleepQuality: Float,
        weather: String,
        socialInteraction: Float,
        music: String
    ): MoodResult {

        // --- Energy Score (0–100) ---
        val energyFromSleep  = sleepQuality * 0.4f
        val energyFromMusic  = when (music) { "Energetic" -> 40f; "Calm" -> 20f; else -> 5f }
        val energyFromSocial = if (socialInteraction in 30f..70f) 20f else 5f
        val energyScore = (energyFromSleep + energyFromMusic + energyFromSocial).coerceIn(0f, 100f)

        // --- Stress Score (0–100) ---
        val stressFromSleep   = (100f - sleepQuality) * 0.3f
        val stressFromWeather = when (weather) { "Rainy" -> 25f; "Cloudy" -> 10f; else -> 0f }
        val stressFromSocial  = when {
            socialInteraction < 20f -> 25f
            socialInteraction > 80f -> 20f
            else -> 0f
        }
        val stressScore = (stressFromSleep + stressFromWeather + stressFromSocial).coerceIn(0f, 100f)

        // --- Positivity Score (0–100) ---
        val positivityFromSleep   = sleepQuality * 0.35f
        val positivityFromWeather = when (weather) { "Sunny" -> 35f; "Cloudy" -> 15f; else -> 0f }
        val positivityFromSocial  = when {
            socialInteraction in 30f..70f -> 20f
            socialInteraction > 70f       -> 10f
            else -> 0f
        }
        val positivityFromMusic = when (music) { "Calm" -> 10f; "Energetic" -> 5f; else -> 0f }
        val positivityScore = (positivityFromSleep + positivityFromWeather + positivityFromSocial + positivityFromMusic).coerceIn(0f, 100f)

        // --- Map to Mood ---
        return when {
            stressScore > 55f && sleepQuality < 30f && socialInteraction < 25f ->
                MoodResult("😩", "Burnt Out",
                    "You're running on empty. Rest, hydrate, and be kind to yourself today.",
                    R.color.mood_burnout_bg, R.color.mood_burnout_accent)

            stressScore > 50f ->
                MoodResult("😟", "Stressed",
                    "Things feel heavy right now. A short walk or a break might help reset.",
                    R.color.mood_stressed_bg, R.color.mood_stressed_accent)

            energyScore > 70f && positivityScore > 60f && music == "Energetic" ->
                MoodResult("😃", "Excited!",
                    "You're buzzing with energy! Channel it into something creative or social.",
                    R.color.mood_excited_bg, R.color.mood_excited_accent)

            sleepQuality > 65f && weather == "Sunny" && socialInteraction in 30f..70f && music == "Calm" ->
                MoodResult("😌", "Calm & Productive",
                    "You're in your sweet spot — focused, grounded, and ready to thrive.",
                    R.color.mood_calm_bg, R.color.mood_calm_accent)

            positivityScore > 65f && sleepQuality > 50f ->
                MoodResult("😊", "Happy",
                    "Good vibes all around! You're in a great headspace today.",
                    R.color.mood_happy_bg, R.color.mood_happy_accent)

            sleepQuality > 55f && music == "Calm" && socialInteraction < 60f ->
                MoodResult("🎯", "Focused",
                    "Your mind is sharp and clear. Great time to tackle something meaningful.",
                    R.color.mood_focused_bg, R.color.mood_focused_accent)

            energyScore < 40f && stressScore < 35f ->
                MoodResult("😶", "Mellow",
                    "You're in a quiet, neutral place. Nothing wrong with a slow, easy day.",
                    R.color.mood_mellow_bg, R.color.mood_mellow_accent)

            socialInteraction > 75f && music == "Energetic" && sleepQuality < 45f ->
                MoodResult("🤯", "Overwhelmed",
                    "Too much input at once! Try some quiet time and a good night's sleep.",
                    R.color.mood_overwhelmed_bg, R.color.mood_overwhelmed_accent)

            else ->
                MoodResult("🙂", "Okay",
                    "You're doing alright. Not every day has to be extraordinary.",
                    R.color.mood_okay_bg, R.color.mood_okay_accent)
        }
    }
}

// ─── Data Model ───────────────────────────────────────────────────────────────

data class MoodResult(
    val emoji: String,
    val title: String,
    val description: String,
    val cardColorRes: Int,   // reference to colors.xml entry
    val accentColorRes: Int
)