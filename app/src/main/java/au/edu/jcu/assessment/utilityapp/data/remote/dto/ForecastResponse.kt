package au.edu.jcu.assessment.utilityapp.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * JSON returned by Open-Meteo `/v1/forecast`. Only the fields the app requests are mapped.
 * Open-Meteo `/v1/forecast` 返回的 JSON。只映射应用请求的字段。
 */
data class ForecastResponse(
    val current: CurrentDto,
    val daily: DailyDto,
)

data class CurrentDto(
    /**
     * Local time of the reading, e.g. "2026-10-18T10:15".
     * 读数的当地时间，例如 "2026-10-18T10:15"。
     */
    val time: String,
    @SerializedName("temperature_2m") val temperature: Double,
    @SerializedName("apparent_temperature") val apparentTemperature: Double,
    @SerializedName("relative_humidity_2m") val humidity: Int,
    @SerializedName("weather_code") val weatherCode: Int,
    @SerializedName("wind_speed_10m") val windSpeed: Double,
    @SerializedName("uv_index") val uvIndex: Double,
    /**
     * 1 during daylight, 0 at night.
     * 白天为 1，夜间为 0。
     */
    @SerializedName("is_day") val isDay: Int,
)

/**
 * Daily values come back as arrays with one entry per day; the app asks for one day only.
 * 每日数据以数组形式返回，每天一个元素；应用只请求一天。
 */
data class DailyDto(
    @SerializedName("temperature_2m_max") val maxTemperature: List<Double>,
    @SerializedName("temperature_2m_min") val minTemperature: List<Double>,
    // Can be null for some locations, so the element type is nullable.
    // 某些地点可能为 null，因此元素类型是可空的。
    @SerializedName("precipitation_probability_max") val precipitationProbabilityMax: List<Int?>,
    @SerializedName("uv_index_max") val uvIndexMax: List<Double?>,
    val sunrise: List<String>,
    val sunset: List<String>,
)
