package au.edu.jcu.assessment.utilityapp.domain.model

/**
 * Temperature unit chosen in Settings.
 * 在设置中选择的温度单位。
 *
 * @property apiValue value sent to Open-Meteo's `temperature_unit` query parameter.
 *     发送给 Open-Meteo `temperature_unit` 查询参数的值。
 * @property symbol suffix shown after temperatures in the UI.
 *     UI 中显示在温度后面的后缀。
 */
enum class TemperatureUnit(val apiValue: String, val symbol: String) {
    CELSIUS("celsius", "°C"),
    FAHRENHEIT("fahrenheit", "°F"),
}
