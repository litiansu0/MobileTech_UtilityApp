package au.edu.jcu.assessment.utilityapp.data.remote.dto

/**
 * JSON returned by Open-Meteo `/v1/search`.
 * Open-Meteo `/v1/search` 返回的 JSON。
 */
data class GeocodingResponse(
    // The API leaves out "results" entirely when nothing matches.
    // 没有匹配结果时，API 会完全省略 "results" 字段。
    val results: List<GeocodingResultDto>?,
)

data class GeocodingResultDto(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?,
    /**
     * State or province, e.g. "Queensland".
     * 州或省，例如 "Queensland"（昆士兰州）。
     */
    val admin1: String?,
)
