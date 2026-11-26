package au.edu.jcu.assessment.utilityapp.domain.model

/**
 * Optional detail tiles the user can show or hide on the main screen.
 * 用户可在主屏幕上显示或隐藏的可选详情小卡片。
 */
enum class Metric {
    RAIN,
    UV,
    WIND,
    HUMIDITY,
    SUN_TIMES,
}

/**
 * Everything the Settings screen controls. Kept in memory only (the assignment
 * does not require settings to persist).
 *
 * 设置屏幕控制的所有内容。仅保存在内存中（作业
 * 不要求设置持久化）。
 */
data class UserSettings(
    val city: City = City.BRISBANE,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    /**
     * Suggest an umbrella when the chance of rain is at least this many percent.
     * 降雨概率至少达到该百分比时建议带伞。
     */
    val umbrellaThreshold: Int = 40,
    /**
     * Personal adjustment in °C for clothing advice. Positive = "I feel the cold" (advice
     * treats the day as colder), negative = "I feel the heat".
     *
     * 穿衣建议的个人调节值（°C）。正值 = “我怕冷”（建议
     * 会把当天当作更冷），负值 = “我怕热”。
     */
    val coldOffset: Int = 0,
    val visibleMetrics: Set<Metric> = setOf(Metric.RAIN, Metric.UV, Metric.WIND),
) {
    companion object {
        val UMBRELLA_THRESHOLD_RANGE = 0..100
        val COLD_OFFSET_RANGE = -5..5
    }
}
