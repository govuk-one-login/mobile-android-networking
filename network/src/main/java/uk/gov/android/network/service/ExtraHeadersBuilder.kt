package uk.gov.android.network.service

import uk.gov.android.network.attestation.ClientAttestationProvider
import uk.gov.android.network.auth.AuthenticationProvider
import uk.gov.android.network.client.config.RequestConfig
import uk.gov.android.network.client.headers.AttestationHeaderReader
import uk.gov.android.network.client.headers.AuthorisationHeaderReader
import uk.gov.android.network.client.headers.RefreshDPoPHeaderReader
import uk.gov.android.network.dpop.DPoPProvider
import uk.gov.android.network.http.Header
import uk.gov.android.network.util.NetworkingResult

/**
 * Builds the attestation, authorisation and DPoP headers requested by a [RequestConfig].
 *
 * Shared by the NetworkService implementations.
 */
internal class ExtraHeadersBuilder {
    private var attestationHeaderReader = AttestationHeaderReader(null)
    private var authorisationHeaderReader = AuthorisationHeaderReader(null)
    private var refreshDPoPHeaderReader = RefreshDPoPHeaderReader(null)

    fun setAuthenticationProvider(authenticationProvider: AuthenticationProvider?) {
        authorisationHeaderReader = AuthorisationHeaderReader(authenticationProvider)
    }

    fun setClientAttestationProvider(clientAttestationProvider: ClientAttestationProvider?) {
        attestationHeaderReader = AttestationHeaderReader(clientAttestationProvider)
    }

    fun setDPoPProvider(dpopProvider: DPoPProvider?) {
        refreshDPoPHeaderReader = RefreshDPoPHeaderReader(dpopProvider)
    }

    suspend fun build(config: RequestConfig): NetworkingResult<List<Header>> {
        val attestationHeaders =
            if (config.attestation) {
                when (val result = attestationHeaderReader.getHeaders()) {
                    is NetworkingResult.Failure -> return NetworkingResult.Failure(result.exception)
                    is NetworkingResult.Success -> result.value
                }
            } else {
                emptyList()
            }

        val authHeader =
            if (config.authentication != null) {
                when (
                    val result = authorisationHeaderReader.getHeader(config.authentication)
                ) {
                    is NetworkingResult.Failure -> return NetworkingResult.Failure(result.exception)
                    is NetworkingResult.Success -> result.value
                }
            } else {
                null
            }

        val refreshDPoPHeader =
            if (config.refreshDPoP) {
                when (val result = refreshDPoPHeaderReader.getHeader()) {
                    is NetworkingResult.Failure -> return NetworkingResult.Failure(result.exception)
                    is NetworkingResult.Success -> result.value
                }
            } else {
                null
            }

        return NetworkingResult.Success(
            attestationHeaders +
                listOfNotNull(
                    authHeader,
                    refreshDPoPHeader,
                ),
        )
    }
}
