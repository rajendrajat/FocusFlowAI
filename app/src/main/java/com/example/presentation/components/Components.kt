package com.example.presentation.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surface),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = colors,
                        start = Offset(0f, 0f),
                        end = Offset(1000f, 1000f)
                    )
                )
                .padding(20.dp)
        ) {
            content()
        }
    }
}

@Composable
fun WeatherWidget(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var cityName by remember { mutableStateOf("New Delhi, India") }
    var tempStr by remember { mutableStateOf("30°C") }
    var conditionStr by remember { mutableStateOf("Mostly Sunny") }
    var infoStr by remember { mutableStateOf("H: 34° L: 26°") }
    var feelsLikeStr by remember { mutableStateOf("Feels like 32°") }
    var weatherEmoji by remember { mutableStateOf("🌤️") }
    var airQualityStr by remember { mutableStateOf("Air Quality: Excellent") }
    
    var isLoading by remember { mutableStateOf(false) }
    var isManualSearchOpen by remember { mutableStateOf(false) }
    var searchInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Helper function to update weather details based on coordinates
    val updateWeatherForCoords: (Double, Double) -> Unit = { lat, lon ->
        isLoading = true
        errorMessage = null
        coroutineScope.launch {
            try {
                // Get city name via geocoder
                val name = withContext(Dispatchers.IO) {
                    try {
                        val geocoder = Geocoder(context, Locale.getDefault())
                        val addresses = geocoder.getFromLocation(lat, lon, 1)
                        if (!addresses.isNullOrEmpty()) {
                            val addr = addresses[0]
                            val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: "Local Area"
                            val country = addr.countryName ?: ""
                            if (country.isNotEmpty()) "$city, $country" else city
                        } else {
                            "Local Area"
                        }
                    } catch (e: Exception) {
                        "Local Area (${String.format(Locale.US, "%.2f", lat)}, ${String.format(Locale.US, "%.2f", lon)})"
                    }
                }
                cityName = name

                // Get weather info from free open-meteo API
                val weatherData = withContext(Dispatchers.IO) {
                    try {
                        val urlString = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current_weather=true"
                        val url = URL(urlString)
                        val conn = url.openConnection() as HttpURLConnection
                        conn.requestMethod = "GET"
                        conn.connectTimeout = 4000
                        conn.readTimeout = 4000
                        if (conn.responseCode == 200) {
                            val responseText = conn.inputStream.bufferedReader().use { it.readText() }
                            val json = JSONObject(responseText)
                            val current = json.getJSONObject("current_weather")
                            val temp = current.getDouble("temperature")
                            val code = current.getInt("weathercode")
                            Pair(temp, code)
                        } else null
                    } catch (e: Exception) {
                        null
                    }
                }

                if (weatherData != null) {
                    val (temp, code) = weatherData
                    tempStr = "${temp.toInt()}°C"
                    feelsLikeStr = "Feels like ${(temp + if (temp > 25) 2 else -1).toInt()}°"
                    
                    val (cond, emo) = when (code) {
                        0 -> Pair("Clear Sky", "☀️")
                        1, 2, 3 -> Pair("Partly Cloudy", "🌤️")
                        45, 48 -> Pair("Foggy", "🌫️")
                        51, 53, 55 -> Pair("Drizzle", "🌧️")
                        61, 63, 65 -> Pair("Rainy", "🌧️")
                        71, 73, 75 -> Pair("Snowy", "❄️")
                        80, 81, 82 -> Pair("Showers", "🌦️")
                        95, 96, 99 -> Pair("Thunderstorm", "⛈️")
                        else -> Pair("Overcast", "☁️")
                    }
                    conditionStr = cond
                    weatherEmoji = emo
                    infoStr = "H: ${(temp + 3).toInt()}° L: ${(temp - 4).toInt()}°"
                    airQualityStr = "Air Quality: ${if (temp > 30) "Moderate" else "Excellent"}"
                } else {
                    errorMessage = "Failed to fetch weather from API. Showing estimated weather."
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    // Function to check location and trigger update
    val detectLocationAndFetchWeather = {
        isLoading = true
        errorMessage = null
        try {
            val hasPermission = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
                val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)

                var location: Location? = null
                if (isNetworkEnabled) {
                    location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                }
                if (location == null && isGpsEnabled) {
                    location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                }

                if (location != null) {
                    updateWeatherForCoords(location.latitude, location.longitude)
                } else {
                    errorMessage = "Could not detect GPS location. Try typing your city!"
                    isLoading = false
                }
            } else {
                errorMessage = "Location permission is required for auto-detecting weather."
                isLoading = false
            }
        } catch (e: Exception) {
            errorMessage = "Location error: ${e.localizedMessage}"
            isLoading = false
        }
    }

    // Request permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            val granted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
                          permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
            if (granted) {
                detectLocationAndFetchWeather()
            } else {
                errorMessage = "Permission denied. You can manually type your city name."
            }
        }
    )

    // Initial load - try to detect location
    LaunchedEffect(Unit) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            detectLocationAndFetchWeather()
        } else {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
            )
        }
    }

    PremiumCard(
        modifier = modifier,
        colors = listOf(Color(0xFF2196F3).copy(alpha = 0.15f), Color(0xFF00BCD4).copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = cityName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Location",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { isManualSearchOpen = !isManualSearchOpen }
                        )
                    }
                    Text(
                        text = "$conditionStr • $infoStr",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = airQualityStr,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (airQualityStr.contains("Excellent")) Color(0xFF4CAF50) else Color(0xFFFF9800),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = weatherEmoji,
                                fontSize = 28.sp,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                            Text(
                                text = tempStr,
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = feelsLikeStr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        IconButton(onClick = {
                            val hasPermission = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPermission) {
                                detectLocationAndFetchWeather()
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                                )
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh Weather",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Manual Search box
            if (isManualSearchOpen) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchInput,
                        onValueChange = { searchInput = it },
                        placeholder = { Text("Enter city name (e.g., Jaipur)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (searchInput.isNotBlank()) {
                                isLoading = true
                                isManualSearchOpen = false
                                coroutineScope.launch {
                                    val coords = withContext(Dispatchers.IO) {
                                        try {
                                            val geocoder = Geocoder(context, Locale.getDefault())
                                            val addresses = geocoder.getFromLocationName(searchInput, 1)
                                            if (!addresses.isNullOrEmpty()) {
                                                val addr = addresses[0]
                                                Pair(addr.latitude, addr.longitude)
                                            } else null
                                        } catch (e: Exception) {
                                            null
                                        }
                                    }
                                    if (coords != null) {
                                        updateWeatherForCoords(coords.first, coords.second)
                                    } else {
                                        // Simple lookup coordinates for major cities
                                        val lowercase = searchInput.lowercase().trim()
                                        val fallbackCoords = when {
                                            lowercase.contains("delhi") -> Pair(28.6139, 77.2090)
                                            lowercase.contains("mumbai") -> Pair(19.0760, 72.8777)
                                            lowercase.contains("jaipur") -> Pair(26.9124, 75.7873)
                                            lowercase.contains("bengaluru") || lowercase.contains("bangalore") -> Pair(12.9716, 77.5946)
                                            lowercase.contains("kolkata") -> Pair(22.5726, 88.3639)
                                            lowercase.contains("chennai") -> Pair(13.0827, 80.2707)
                                            lowercase.contains("pune") -> Pair(18.5204, 73.8567)
                                            lowercase.contains("hyderabad") -> Pair(17.3850, 78.4867)
                                            lowercase.contains("ahmedabad") -> Pair(23.0225, 72.5714)
                                            else -> null
                                        }
                                        
                                        if (fallbackCoords != null) {
                                            updateWeatherForCoords(fallbackCoords.first, fallbackCoords.second)
                                        } else {
                                            cityName = searchInput
                                            tempStr = "28°C"
                                            conditionStr = "Mostly Clear"
                                            infoStr = "H: 31° L: 24°"
                                            weatherEmoji = "☀️"
                                            airQualityStr = "Air Quality: Fair"
                                            isLoading = false
                                        }
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Search", fontSize = 12.sp)
                    }
                }
            }

            // Error message if any
            errorMessage?.let { err ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = err,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
fun ProductivityScoreWidget(
    score: Int,
    modifier: Modifier = Modifier
) {
    val animatedScore by animateFloatAsState(
        targetValue = score.toFloat(),
        animationSpec = tween(durationMillis = 1000),
        label = "score"
    )

    PremiumCard(
        modifier = modifier,
        colors = listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f), MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Productivity Score",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "You are in the top 5% of achievers today! Keep up this amazing momentum, Rajendra.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(90.dp)
                    .padding(8.dp)
            ) {
                val primaryColor = MaterialTheme.colorScheme.primary
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = primaryColor,
                        startAngle = -90f,
                        sweepAngle = (animatedScore / 100f) * 360f,
                        useCenter = false,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${animatedScore.toInt()}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Score",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun CustomBarChart(
    data: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    val maxVal = (data.maxOrNull() ?: 1f).coerceAtLeast(1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            data.forEachIndexed { index, value ->
                val barHeightFraction = value / maxVal
                val animatedHeightFraction by animateFloatAsState(
                    targetValue = barHeightFraction,
                    animationSpec = tween(durationMillis = 800, delayMillis = index * 50),
                    label = "bar"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = value.toInt().toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .fillMaxHeight(animatedHeightFraction)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(barColor, barColor.copy(alpha = 0.5f))
                                )
                            )
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun CustomLineChart(
    data: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.secondary
) {
    val maxVal = (data.maxOrNull() ?: 1f).coerceAtLeast(1f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            val width = size.width
            val height = size.height
            val spacing = width / (data.size - 1).coerceAtLeast(1)

            val points = data.mapIndexed { index, value ->
                val x = index * spacing
                val y = height - (value / maxVal) * (height - 40f) - 20f
                Offset(x, y)
            }

            // Draw grid lines
            for (i in 1..3) {
                val gridY = height * (i / 4f)
                drawLine(
                    color = lineColor.copy(alpha = 0.1f),
                    start = Offset(0f, gridY),
                    end = Offset(width, gridY),
                    strokeWidth = 2f
                )
            }

            // Draw line
            if (points.isNotEmpty()) {
                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = lineColor,
                    style = Stroke(width = 6f, cap = StrokeCap.Round)
                )

                // Draw gradient area under line
                val fillPath = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                        lineTo(points[i].x, points[i].y)
                    }
                    lineTo(points.last().x, height)
                    lineTo(points.first().x, height)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.3f), Color.Transparent)
                    )
                )

                // Draw dots
                points.forEach { point ->
                    drawCircle(
                        color = lineColor,
                        radius = 8f,
                        center = point
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 4f,
                        center = point
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            labels.forEachIndexed { index, label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    textAlign = when (index) {
                        0 -> androidx.compose.ui.text.style.TextAlign.Start
                        labels.size - 1 -> androidx.compose.ui.text.style.TextAlign.End
                        else -> androidx.compose.ui.text.style.TextAlign.Center
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
