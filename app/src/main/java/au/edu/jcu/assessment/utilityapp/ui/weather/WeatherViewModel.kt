package au.edu.jcu.assessment.utilityapp.ui.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import au.edu.jcu.assessment.utilityapp.WeatherApplication
import au.edu.jcu.assessment.utilityapp.data.repository.SettingsRepository
import au.edu.jcu.assessment.utilityapp.data.repository.WeatherRepository
import au.edu.jcu.assessment.utilityapp.domain.OutfitAdvisor
import au.edu.jcu.assessment.utilityapp.domain.model.City
import au.edu.jcu.assessment.utilityapp.domain.model.TemperatureUnit
import au.edu.jcu.assessment.utilityapp.domain.model.Weather
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Loads the weather for the city chosen in Settings and exposes it, with today's advice,
 * as [uiState].
 *
 * - City or temperature unit changes → download the weather again.
 * - Any other setting change (umbrella threshold, cold offset, visible tiles) → only rebuild
 *   the UI state from the weather already downloaded.
 *
 * 加载设置中所选城市的天气，并连同今天的建议一起
 * 通过 [uiState] 对外提供。
 *
 * - 城市或温度单位变化 → 重新下载天气。
 * - 其他设置变化（雨伞阈值、怕冷调节、显示的小卡片）→ 仅用已下载的
 *   天气重新构建 UI 状态。
 */
class WeatherViewModel(
    private val weatherRepository: WeatherRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    /**
     * Result of the latest download, before advice is added.
     * 最近一次下载的结果，尚未加入建议。
     */
    private sealed interface LoadState {
        data object Loading : LoadState
        data class Loaded(
            val city: City,
            val weather: Weather,
            val isRefreshing: Boolean = false,
            /**
             * Set when a refresh failed; [weather] is then the older data still on screen.
             * 刷新失败时设置；此时 [weather] 为仍显示在屏幕上的较旧数据。
             */
            val refreshError: ErrorReason? = null,
        ) : LoadState
        data class Failed(val reason: ErrorReason) : LoadState
    }

    private val loadState = MutableStateFlow<LoadState>(LoadState.Loading)

    // The request in progress, so a newer request can cancel an older one.
    // 正在进行的请求，以便新的请求可以取消旧的请求。
    private var loadJob: Job? = null

    val uiState: StateFlow<WeatherUiState> =
        combine(loadState, settingsRepository.settings) { load, settings ->
            when (load) {
                LoadState.Loading -> WeatherUiState.Loading
                is LoadState.Failed -> WeatherUiState.Error(load.reason)
                is LoadState.Loaded -> WeatherUiState.Success(
                    city = load.city,
                    weather = load.weather,
                    advice = OutfitAdvisor.advise(load.weather, settings),
                    visibleMetrics = settings.visibleMetrics,
                    isRefreshing = load.isRefreshing,
                    refreshError = load.refreshError,
                )
            }
        }.stateIn(
            scope = viewModelScope,
            // Keep running for 5 s after the screen goes away, e.g. during rotation.
            // 屏幕离开后继续运行 5 秒，例如在屏幕旋转期间。
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WeatherUiState.Loading,
        )

    init {
        viewModelScope.launch {
            settingsRepository.settings
                .map { it.city to it.temperatureUnit }
                .distinctUntilChanged()
                .collect { (city, unit) -> loadWeather(city, unit) }
        }
    }

    /**
     * Called by pull-to-refresh and the refresh and retry buttons.
     * 由下拉刷新以及刷新和重试按钮调用。
     */
    fun refresh() {
        val settings = settingsRepository.settings.value
        loadWeather(settings.city, settings.temperatureUnit)
    }

    private fun loadWeather(city: City, unit: TemperatureUnit) {
        loadJob?.cancel()

        // Refreshing the same city and unit keeps the current weather on screen while the new
        // data loads. A different city or unit shows the full loading screen instead, so old
        // data is never shown under the wrong name or unit.
        // 刷新同一城市和单位时，新数据加载期间当前天气仍保留在屏幕上。
        // 若城市或单位不同，则显示完整的加载界面，以免旧数据
        // 显示在错误的城市名或单位下。
        val shown = (loadState.value as? LoadState.Loaded)
            ?.takeIf { it.city == city && it.weather.unit == unit }
        loadState.value = shown?.copy(isRefreshing = true, refreshError = null) ?: LoadState.Loading

        loadJob = viewModelScope.launch {
            loadState.value = try {
                LoadState.Loaded(city, weatherRepository.getWeather(city, unit))
            } catch (e: CancellationException) {
                throw e // A newer request replaced this one; let the coroutine stop normally.（新的请求取代了这一个；让协程正常结束。）
            } catch (e: Exception) {
                // IOException = no connection; anything else = HTTP error or unexpected JSON.
                // IOException = 无网络连接；其他情况 = HTTP 错误或意外的 JSON。
                val reason = if (e is IOException) ErrorReason.NETWORK else ErrorReason.SERVER
                // A failed refresh keeps the older weather visible and just reports the problem.
                // 刷新失败时保留较旧的天气，只提示出现的问题。
                shown?.copy(isRefreshing = false, refreshError = reason) ?: LoadState.Failed(reason)
            }
        }
    }

    companion object {
        /**
         * Builds the ViewModel with repositories from the app's [WeatherApplication.container].
         * 使用应用 [WeatherApplication.container] 中的仓库构建 ViewModel。
         */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as WeatherApplication).container
                WeatherViewModel(container.weatherRepository, container.settingsRepository)
            }
        }
    }
}
