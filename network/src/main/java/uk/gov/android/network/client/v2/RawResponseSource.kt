package uk.gov.android.network.client.v2

/** Where the bytes of a [RawHttpResponse] came from. */
enum class RawResponseSource {
    /** Downloaded: the server sent a full response. */
    NETWORK,

    /** The server answered 304 Not Modified, so the stored bytes were reused and refreshed. */
    REVALIDATED,

    /** Served from the cache without contacting the server. */
    CACHE,

    /** Retrieval failed, so a stored entry the headers allow reusing was served instead. */
    STALE,
}
