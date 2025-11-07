package com.example.projectclima

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import com.example.projectclima.databinding.ActivityMainBinding
import com.example.projectclima.viewmodel.ViewModelFactory
import com.example.projectclima.viewmodel.WeatherViewModel
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val weatherViewModel: WeatherViewModel by viewModels {
        ViewModelFactory.getInstance(this)
    }

    // Replace with your actual OpenWeatherMap API key
    private val apiKey = "967d98d7bfb243ce02ab49873608e69c"
    private val city = "Durban,ZA"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize View Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupObservers()
        setupClickListeners()

        // Load initial weather data
        weatherViewModel.fetchWeather(city, apiKey)
    }

    private fun setupObservers() {
        weatherViewModel.weatherData.observe(this, Observer { weather ->
            weather?.let {
                updateUI(weather)
            }
        })

        weatherViewModel.isLoading.observe(this, Observer { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnRefresh.isEnabled = !isLoading
            binding.btnForceRefresh.isEnabled = !isLoading
        })

        weatherViewModel.errorMessage.observe(this, Observer { error ->
            error?.let {
                binding.tvError.text = it
                binding.tvError.visibility = View.VISIBLE
                Toast.makeText(this, it, Toast.LENGTH_LONG).show()
            }
        })

        weatherViewModel.isOfflineData.observe(this, Observer { isOffline ->
            if (isOffline) {
                binding.tvOfflineIndicator.visibility = View.VISIBLE
                binding.tvOfflineIndicator.text = "📱 Offline Data"
            } else {
                binding.tvOfflineIndicator.visibility = View.GONE
            }
        })
    }

    private fun setupClickListeners() {
        binding.btnRefresh.setOnClickListener {
            binding.tvError.visibility = View.GONE
            weatherViewModel.fetchWeather(city, apiKey)
        }

        binding.btnForceRefresh.setOnClickListener {
            binding.tvError.visibility = View.GONE
            weatherViewModel.forceRefresh(city, apiKey)
        }

        binding.btnSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }

    private fun updateUI(weather: com.example.projectclima.data.WeatherResponse) {
        binding.tvCityName.text = "${weather.cityName}, KZN"
        binding.tvTemperature.text = "${weather.main.temperature.toInt()}°C"
        binding.tvWeatherDescription.text = weather.weather.firstOrNull()?.description?.replaceFirstChar { it.uppercase() } ?: "--"

        binding.tvFeelsLike.text = "${weather.main.feelsLike.toInt()}°C"
        binding.tvHumidity.text = "${weather.main.humidity}%"
        binding.tvWindSpeed.text = "${weather.wind.speed} m/s"
        binding.tvPressure.text = "${weather.main.pressure} hPa"

        binding.tvError.visibility = View.GONE
    }
}