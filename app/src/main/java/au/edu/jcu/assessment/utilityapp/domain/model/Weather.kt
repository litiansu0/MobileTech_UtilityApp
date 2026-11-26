package au.edu.jcu.assessment.utilityapp.domain.model

import java.time.LocalDateTime

/**
 * Today's weather for one city, already converted from the API's JSON into app-friendly types.
 * Temperatures are in [unit]; times are local to the city.
 *
 * 某个城市今天的天气，已从 API 的 JSON 转换为便于应用使用的类型。
 * 温度单位为 [unit]；时间为该城市的当地时间。
 */
data class Weather(
    val temperature: Double,
    val apparentTemperature: Double,
    val maxTemperature: Double,
    val minTemperature: Double,
    val unit: TemperatureUnit,
    /**
     * WMO weather code, e.g. 0 = clear sky, 61 = light rain.
     * WMO 天气代码，例如 0 = 晴空，61 = 小雨。
     */
    val weatherCode: Int,
    val isDay: Boolean,
    /**
     * Highest chance of rain today, 0–100 %.
     * 今天的最高降雨概率，0–100 %。
     */
    val precipitationProbability: Int,
    /**
     * UV index right now.
     * 当前的紫外线指数。
     */
    val uvIndex: Double,
    /**
     * Highest UV index expected today; used for sun-protection advice.
     * 今天预计的最高紫外线指数；用于防晒建议。
     */
    val uvIndexMax: Double,
    val windSpeedKmh: Double,
    val humidity: Int,
    val sunrise: LocalDateTime,
    val sunset: LocalDateTime,
    /**
     * Time of the reading, in the city's local time.
     * 读数时间，按城市当地时间。
     */
    val updatedAt: LocalDateTime,
)
