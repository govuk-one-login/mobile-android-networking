package uk.gov.android.network.service.v3

import uk.gov.android.network.api.v2.ApiRequest
import uk.gov.android.network.client.config.RequestConfigBuilder

/**
 * [NetworkService] makes HTTP requests and returns success or failure.
 *
 * Supports appending authentication, attestation, and DPoP headers to requests.
 *
 * Responses are read as bytes, so binary content is returned exactly. Use [makeStringRequest]
 * for text responses.
 *
 * @see [RequestConfigBuilder]
 */
interface NetworkService {
    /**
     * Make an HTTP request and return the exact response body bytes.
     *
     * @param apiRequest The base API request
     * @param configure Configure extra behaviour such as authentication, attestation and DPoP
     * @return The API response or error. Successful and failure responses include the body bytes
     */
    suspend fun makeByteRequest(
        apiRequest: ApiRequest,
        configure: RequestConfigBuilder.() -> Unit = { },
    ): NetworkServiceByteResponse

    /**
     * Make an HTTP request and return the response body decoded as text, using the charset from
     * the response `Content-Type` (UTF-8 if there is none).
     *
     * @param apiRequest The base API request
     * @param configure Configure extra behaviour such as authentication, attestation and DPoP
     * @return The API response or error. Successful and failure responses include the body text
     */
    suspend fun makeStringRequest(
        apiRequest: ApiRequest,
        configure: RequestConfigBuilder.() -> Unit = { },
    ): NetworkServiceStringResponse
}
