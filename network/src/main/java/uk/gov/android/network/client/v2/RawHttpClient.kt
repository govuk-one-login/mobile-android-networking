package uk.gov.android.network.client.v2

/** Low-level HTTP client for binary resources, with a persistent cache usable offline. */
interface RawHttpClient {
    /**
     * GET [url].
     *
     * @param forceRevalidation check with the server even if the stored response is still fresh.
     *   No stale fallback is used in this case.
     * @return the response for any status. A 2xx is returned from the network or the cache.
     *   Otherwise a permitted stored entry is returned if there is one, else the response itself.
     * @throws kotlinx.io.IOException when retrieval failed and no stored entry may be served
     */
    suspend fun get(
        url: String,
        headers: List<Pair<String, String>> = emptyList(),
        forceRevalidation: Boolean = false,
    ): RawHttpResponse

    /**
     * The stored entry for [url], whatever its age, without contacting the server.
     * Returns null if nothing is stored.
     */
    suspend fun cached(url: String): RawHttpResponse?
}
