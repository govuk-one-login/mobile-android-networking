package uk.gov.android.network.client.v3

import uk.gov.android.network.api.v2.ApiRequest

/**
 * [GenericHttpClient] that can be configured with a pre-defined response or exception to throw,
 * which may be useful for testing.
 */
class StubHttpClient : GenericHttpClient {
    var response: GenericHttpResponse? = null
    var exception: Exception? = null

    /**
     * The most recent request sent to [requestBytes]
     */
    var receivedRequest: ApiRequest? = null

    override suspend fun requestBytes(request: ApiRequest): GenericHttpResponse {
        receivedRequest = request
        exception?.let { throw it }
        return response!!
    }
}
