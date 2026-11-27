package uk.gov.android.network.client.v2

/** A raw HTTP response: status, all headers, the unmodified body bytes and where they came from. */
class RawHttpResponse(
    val status: Int,
    val headers: Map<String, List<String>>,
    val body: ByteArray,
    val source: RawResponseSource = RawResponseSource.NETWORK,
) {
    fun header(name: String): String? =
        headers.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value?.firstOrNull()
}
