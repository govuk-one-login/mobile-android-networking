package uk.gov.android.network.service.v3

import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import uk.gov.android.network.api.v2.ApiRequest
import uk.gov.android.network.api.v2.withHeaders
import uk.gov.android.network.api.v3.ApiResponse
import uk.gov.android.network.attestation.ClientAttestationProvider
import uk.gov.android.network.auth.AuthenticationProvider
import uk.gov.android.network.client.config.RequestConfigBuilder
import uk.gov.android.network.client.v3.GenericHttpClient
import uk.gov.android.network.client.v3.GenericHttpResponse
import uk.gov.android.network.client.v3.GenericResponseException
import uk.gov.android.network.dpop.DPoPProvider
import uk.gov.android.network.service.ApiRequestException
import uk.gov.android.network.service.ApiResponseException
import uk.gov.android.network.service.ExtraHeadersBuilder
import uk.gov.android.network.service.NetworkingException
import uk.gov.android.network.service.TransportException
import uk.gov.android.network.util.NetworkingResult

/**
 * Default [NetworkService] implementation.
 *
 * To enable authentication, provide an [AuthenticationProvider] using [setAuthenticationProvider].
 * To enable client attestation headers, provide a [ClientAttestationProvider] using [setClientAttestationProvider].
 * To enable demonstrating proof-of-possession (DPoP) headers, provide a [DPoPProvider] using [setDPoPProvider].
 */
class DefaultNetworkService(private val httpClient: GenericHttpClient) : NetworkService {
    private val extraHeadersBuilder = ExtraHeadersBuilder()

    override suspend fun makeByteRequest(
        apiRequest: ApiRequest,
        configure: RequestConfigBuilder.() -> Unit,
    ): NetworkServiceByteResponse = when (val result = execute(apiRequest, configure)) {
        is ApiResponse.Success -> ApiResponse.Success(
            status = result.body.status,
            body = result.body.bodyBytes,
        )

        is ApiResponse.Failure -> ApiResponse.Failure(
            error = result.error,
            status = result.status,
            body = result.body?.bodyBytes,
        )
    }

    override suspend fun makeStringRequest(
        apiRequest: ApiRequest,
        configure: RequestConfigBuilder.() -> Unit,
    ): NetworkServiceStringResponse = when (val result = execute(apiRequest, configure)) {
        is ApiResponse.Success -> ApiResponse.Success(
            status = result.body.status,
            body = result.body.bodyAsText(),
        )

        is ApiResponse.Failure -> ApiResponse.Failure(
            error = result.error,
            status = result.status,
            body = result.body?.bodyAsText(),
        )
    }

    private suspend fun execute(
        apiRequest: ApiRequest,
        configure: RequestConfigBuilder.() -> Unit,
    ): ApiResponse<GenericHttpResponse, GenericHttpResponse, NetworkingException> {
        val config = RequestConfigBuilder().apply { configure() }.build()

        val extraHeaders =
            when (val result = extraHeadersBuilder.build(config)) {
                is NetworkingResult.Failure -> return ApiResponse.Failure(result.exception)
                is NetworkingResult.Success -> result.value
            }

        val response =
            try {
                httpClient.requestBytes(apiRequest.withHeaders(extraHeaders))
            } catch (exception: SerializationException) {
                return ApiResponse.Failure(
                    ApiRequestException("Serialization failed", exception),
                )
            } catch (exception: GenericResponseException) {
                // Unsuccessful (3XX, 4XX, 5XX) response
                return ApiResponse.Failure(
                    error = ApiResponseException(
                        "API responded with ${exception.response.status}",
                        exception,
                    ),
                    status = exception.response.status,
                    body = exception.response,
                )
            } catch (exception: IOException) {
                return ApiResponse.Failure(TransportException(exception))
            }

        // Successful (1XX or 2XX) response
        return ApiResponse.Success(status = response.status, body = response)
    }

    fun setAuthenticationProvider(authenticationProvider: AuthenticationProvider?) {
        extraHeadersBuilder.setAuthenticationProvider(authenticationProvider)
    }

    fun setClientAttestationProvider(clientAttestationProvider: ClientAttestationProvider?) {
        extraHeadersBuilder.setClientAttestationProvider(clientAttestationProvider)
    }

    fun setDPoPProvider(dpopProvider: DPoPProvider?) {
        extraHeadersBuilder.setDPoPProvider(dpopProvider)
    }
}
