package au.edu.jcu.assessment.utilityapp.ui.weather

import au.edu.jcu.assessment.utilityapp.domain.OutfitAdvice
import au.edu.jcu.assessment.utilityapp.domain.model.City
import au.edu.jcu.assessment.utilityapp.domain.model.Metric
import au.edu.jcu.assessment.utilityapp.domain.model.Weather

/**
 * Everything the main screen can be showing at one moment.
 * 主屏幕在某一时刻可能显示的全部状态。
 */
sealed interface WeatherUiState {

    data object Loading : WeatherUiState

    data class Success(
        val city: City,
        val weather: Weather,
        val advice: OutfitAdvice,
        /**
         * Detail tiles the user chose to show in Settings.
         * 用户在设置中选择显示的详情小卡片。
         */
        val visibleMetrics: Set<Metric>,
        /**
         * True while newer data is loading in the background (the old data stays on screen).
         * 后台正在加载新数据时为 true（旧数据仍保留在屏幕上）。
         */
        val isRefreshing: Boolean = false,
        /**
         * Why the last refresh failed, if it did; [weather] is then the older data.
         * 上次刷新失败的原因（如有）；此时 [weather] 为较旧的数据。
         */
        val refreshError: ErrorReason? = null,
    ) : WeatherUiState

    data class Error(val reason: ErrorReason) : WeatherUiState
}

/**
 * Why loading failed. The screen turns this into a message the user can understand.
 * 加载失败的原因。屏幕会将其转换为用户能理解的提示信息。
 */
enum class ErrorReason {
    /**
     * No connection, timeout, DNS failure, etc.
     * 无网络连接、超时、DNS 解析失败等。
     */
    NETWORK,

    /**
     * The server replied with an error or data the app could not read.
     * 服务器返回了错误，或返回了应用无法解析的数据。
     */
    SERVER,
}
