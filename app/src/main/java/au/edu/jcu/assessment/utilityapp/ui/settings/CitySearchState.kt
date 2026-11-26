package au.edu.jcu.assessment.utilityapp.ui.settings

import au.edu.jcu.assessment.utilityapp.domain.model.City

/**
 * What the city search area below the search box is showing.
 * 搜索框下方的城市搜索区域当前显示的内容。
 */
sealed interface CitySearchState {

    /**
     * Nothing typed yet (or fewer than [SettingsViewModel.MIN_QUERY_LENGTH] letters).
     * 尚未输入（或输入少于 [SettingsViewModel.MIN_QUERY_LENGTH] 个字母）。
     */
    data object Idle : CitySearchState

    data object Loading : CitySearchState

    data class Results(val cities: List<City>) : CitySearchState

    data class NoResults(val query: String) : CitySearchState

    data object Error : CitySearchState
}
