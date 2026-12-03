package uk.gov.android.network.client.config

import java.io.File

class HttpCacheConfigBuilder {
    /**
     * Store cached responses in this directory instead of in memory.
     *
     * The directory must be writable by the app, for example `File(context.cacheDir, "http")`.
     * Cached responses are stored unencrypted, so don't use a shared location for sensitive
     * responses.
     */
    var storageDirectory: File? = null

    internal fun build(): HttpCacheConfig = HttpCacheConfig(
        storageDirectory = storageDirectory,
    )
}
