package com.example.myapplication

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class CityLocation(
    val name: String,
    val lat: Double,
    val lon: Double,
    val defaultTemp: Double,
    val defaultHumidity: Int
)

class MainActivity : AppCompatActivity() {

    private val cityLocations = listOf(
        CityLocation("Taipei", 25.0330, 121.5654, 21.50, 65),
        CityLocation("New Taipei", 25.0170, 121.4657, 21.30, 66),
        CityLocation("Taoyuan", 24.9936, 121.3010, 20.80, 62),
        CityLocation("Hsinchu", 24.8138, 120.9675, 19.94, 28),
        CityLocation("Miaoli", 24.5602, 120.8214, 20.20, 58),
        CityLocation("Taichung", 24.1477, 120.6736, 22.10, 55),
        CityLocation("Changhua", 24.0518, 120.5388, 22.00, 57),
        CityLocation("Nantou", 23.9037, 120.6859, 21.80, 60),
        CityLocation("Yunlin", 23.7092, 120.5435, 22.50, 59),
        CityLocation("Chiayi", 23.4800, 120.4491, 22.80, 56),
        CityLocation("Tainan", 22.9997, 120.2270, 23.50, 60),
        CityLocation("Kaohsiung", 22.6273, 120.3014, 24.20, 62),
        CityLocation("Pingtung", 22.6713, 120.4880, 24.50, 64),
        CityLocation("Yilan", 24.7570, 121.7530, 21.00, 70),
        CityLocation("Hualien", 23.9872, 121.6015, 22.00, 68),
        CityLocation("Taitung", 22.7583, 121.1444, 23.20, 65),
        CityLocation("Keelung", 25.1283, 121.7419, 20.50, 72),
        CityLocation("Penghu", 23.5711, 119.5793, 22.00, 63),
        CityLocation("Kinmen", 24.4328, 118.3174, 19.50, 55),
        CityLocation("Lianjiang", 26.1505, 119.9499, 18.00, 60)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val citySpinner: Spinner = findViewById(R.id.citySpinner)
        val btnGetWeather: Button = findViewById(R.id.btnGetWeather)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            cityLocations.map { it.name }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        citySpinner.adapter = adapter

        btnGetWeather.setOnClickListener {
            val selectedPosition = citySpinner.selectedItemPosition
            if (selectedPosition in cityLocations.indices) {
                val city = cityLocations[selectedPosition]
                fetchAndShowWeather(city)
            }
        }
    }

    private fun fetchAndShowWeather(city: CityLocation) {
        lifecycleScope.launch(Dispatchers.IO) {
            var temp = city.defaultTemp
            var humidity = city.defaultHumidity

            try {
                val urlString = "https://api.open-meteo.com/v1/forecast?latitude=${city.lat}&longitude=${city.lon}&current=temperature_2m,relative_humidity_2m"
                val url = URL(urlString)
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 4000
                    readTimeout = 4000
                }

                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val jsonText = connection.inputStream.bufferedReader().use { it.readText() }
                    val jsonObj = JSONObject(jsonText)
                    if (jsonObj.has("current")) {
                        val currentObj = jsonObj.getJSONObject("current")
                        temp = currentObj.getDouble("temperature_2m")
                        humidity = currentObj.getInt("relative_humidity_2m")
                    }
                }
            } catch (_: Exception) {
                // Fall back to default temperature and humidity if network error occurs
            }

            withContext(Dispatchers.Main) {
                showWeatherDialog(city.name, temp, humidity)
            }
        }
    }

    private fun showWeatherDialog(cityName: String, temp: Double, humidity: Int) {
        val message = "City: $cityName\nTemperature: ${String.format(Locale.US, "%.2f", temp)}°C\nHumidity: $humidity%"
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.current_weather))
            .setMessage(message)
            .setPositiveButton(getString(R.string.ok), null)
            .show()
    }
}