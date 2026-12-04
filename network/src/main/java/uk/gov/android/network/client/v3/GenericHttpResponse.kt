package uk.gov.android.network.client.v3

import io.ktor.client.call.body
import io.ktor.client.statement.HttpResponse
import io.ktor.http.charset
import java.nio.charset.Charset

/**
 * A raw HTTP response.
 *
 * The body is held as the exact bytes received, so it is safe for binary content.
 *
 * @property status the HTTP status code
 * @property bodyBytes the exact response body
 * @property charset the charset used by [bodyAsText], taken from the response `Content-Type`
 */
class GenericHttpResponse(
    val status: Int,
    val bodyBytes: ByteArray,
    val charset: Charset = Charsets.UTF_8,
) {
    /**
     * The response body decoded as text using [charset].
     */
    fun bodyAsText(): String = String(bodyBytes, charset)

    override fun equals(other: Any?): Boolean = this === other ||
        (
            other is GenericHttpResponse &&
                status == other.status &&
                charset == other.charset &&
                bodyBytes.contentEquals(other.bodyBytes)
            )

    override fun hashCode(): Int {
        var result = status
        result = 31 * result + charset.hashCode()
        result = 31 * result + bodyBytes.contentHashCode()
        return result
    }

    override fun toString(): String =
        "GenericHttpResponse(status=$status, bodyBytes=${bodyBytes.size} bytes, charset=$charset)"

    companion object {
        /**
         * @throws IllegalStateException If this [HttpResponse] was already consumed (see [HttpResponse.body])
         */
        internal suspend fun fromKtorHttpResponse(httpResponse: HttpResponse): GenericHttpResponse =
            GenericHttpResponse(
                status = httpResponse.status.value,
                bodyBytes = httpResponse.body<ByteArray>(),
                charset = httpResponse.charset() ?: Charsets.UTF_8,
            )
    }
}
