package au.edu.jcu.assessment.utilityapp.domain

import au.edu.jcu.assessment.utilityapp.domain.model.TemperatureUnit
import au.edu.jcu.assessment.utilityapp.domain.model.UserSettings
import au.edu.jcu.assessment.utilityapp.domain.model.Weather
import kotlin.math.roundToInt

/**
 * Today's advice, ready for the UI to turn into text.
 * 今天的建议，供 UI 转换为文字。
 */
data class OutfitAdvice(
    val umbrella: UmbrellaAdvice,
    /**
     * Today's highest UV index, rounded, shown alongside [uvLevel].
     * 今天的最高紫外线指数（已取整），与 [uvLevel] 一起显示。
     */
    val uvIndexMax: Int,
    val uvLevel: UvLevel,
    val clothing: ClothingLevel,
    /**
     * Current wind speed in km/h when it is strong enough to mention, otherwise null.
     * 风力强到值得提醒时为当前风速（km/h），否则为 null。
     */
    val strongWindKmh: Int?,
)

/**
 * Whether to bring an umbrella, and why.
 * 是否需要带伞，以及原因。
 */
data class UmbrellaAdvice(val reason: UmbrellaReason, val rainChance: Int) {
    val needed: Boolean get() = reason != UmbrellaReason.NOT_NEEDED
}

enum class UmbrellaReason { RAINING_NOW, LIKELY_RAIN, NOT_NEEDED }

/**
 * UV risk bands from the WHO UV index scale.
 * 依据 WHO 紫外线指数标准划分的紫外线风险等级。
 */
enum class UvLevel(val minIndex: Int) {
    LOW(0),
    MODERATE(3),
    HIGH(6),
    VERY_HIGH(8),
    EXTREME(11);

    companion object {
        fun fromIndex(index: Int): UvLevel =
            entries.last { index.coerceAtLeast(0) >= it.minIndex }
    }
}

/**
 * What to wear, from the warmest weather to the coldest.
 * 穿什么，按从最暖到最冷的天气排列。
 */
enum class ClothingLevel(val minFeelsLikeCelsius: Int) {
    HOT(28),
    WARM(22),
    MILD(16),
    COOL(10),
    COLD(0),
    FREEZING(Int.MIN_VALUE);

    companion object {
        fun fromFeelsLike(celsius: Double): ClothingLevel =
            entries.first { celsius >= it.minFeelsLikeCelsius }
    }
}

/**
 * Turns raw weather plus the user's preferences into simple "what to take / wear" advice.
 * A pure function with no Android code, so it is easy to unit test.
 *
 * 将原始天气数据与用户偏好转换为简单的“带什么 / 穿什么”建议。
 * 这是不含 Android 代码的纯函数，便于单元测试。
 */
object OutfitAdvisor {

    /**
     * Wind at or above this speed (km/h) is worth a warning: umbrellas struggle and it feels colder.
     * 风速达到或超过该值（km/h）时值得提醒：雨伞难以撑住，且体感会更冷。
     */
    const val STRONG_WIND_KMH = 30

    fun advise(weather: Weather, settings: UserSettings): OutfitAdvice {
        val uvIndexMax = weather.uvIndexMax.roundToInt()
        val wind = weather.windSpeedKmh.roundToInt()
        return OutfitAdvice(
            umbrella = umbrellaAdvice(weather, settings.umbrellaThreshold),
            uvIndexMax = uvIndexMax,
            uvLevel = UvLevel.fromIndex(uvIndexMax),
            clothing = clothingLevel(weather, settings.coldOffset),
            strongWindKmh = wind.takeIf { it >= STRONG_WIND_KMH },
        )
    }

    private fun umbrellaAdvice(weather: Weather, threshold: Int): UmbrellaAdvice {
        val chance = weather.precipitationProbability
        val reason = when {
            WeatherCondition.fromCode(weather.weatherCode).isRainy -> UmbrellaReason.RAINING_NOW
            chance >= threshold -> UmbrellaReason.LIKELY_RAIN
            else -> UmbrellaReason.NOT_NEEDED
        }
        return UmbrellaAdvice(reason, chance)
    }

    /**
     * Uses the feels-like temperature (it already includes wind and humidity), converted to °C
     * so the bands work in either unit. [coldOffset] makes it "feel" colder for people who
     * feel the cold, e.g. an offset of 3 treats 20°C like 17°C.
     *
     * 使用体感温度（已考虑风和湿度），并换算为 °C，
     * 这样各温度区间在两种单位下都适用。[coldOffset] 让怕冷的人“感觉”更冷，
     * 例如偏移 3 会把 20°C 当作 17°C 处理。
     */
    private fun clothingLevel(weather: Weather, coldOffset: Int): ClothingLevel {
        val feelsLikeCelsius = when (weather.unit) {
            TemperatureUnit.CELSIUS -> weather.apparentTemperature
            TemperatureUnit.FAHRENHEIT -> (weather.apparentTemperature - 32) * 5 / 9
        }
        return ClothingLevel.fromFeelsLike(feelsLikeCelsius - coldOffset)
    }
}
