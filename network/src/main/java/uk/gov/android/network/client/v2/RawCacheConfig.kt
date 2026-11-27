package uk.gov.android.network.client.v2

import java.io.File

private const val DEFAULT_CONNECT_MILLIS = 10_000L
private const val DEFAULT_REQUEST_MILLIS = 30_000L

/**
 * Configuration for the persistent cache of a [RawHttpClient].
 *
 * @property directory Reserved for this cache. Create a single client per process for a directory.
 * @property timeouts Bounds for raw requests only.
 */
class RawCacheConfig private constructor(
    val directory: File,
    val timeouts: Timeouts,
) {
    data class Timeouts(
        val connectMillis: Long = DEFAULT_CONNECT_MILLIS,
        val requestMillis: Long = DEFAULT_REQUEST_MILLIS,
    )

    class Builder(private val directory: File) {
        var timeouts: Timeouts = Timeouts()

        fun build(): RawCacheConfig = RawCacheConfig(directory, timeouts)
    }
}
