package uk.gov.android.network.service.v3

import uk.gov.android.network.api.v3.ApiResponse
import uk.gov.android.network.service.NetworkingException

/**
 * [ApiResponse] containing the exact response body bytes and [NetworkingException].
 *
 * @see [NetworkService.makeByteRequest]
 */
typealias NetworkServiceByteResponse = ApiResponse<ByteArray, ByteArray, NetworkingException>

/**
 * [ApiResponse] containing the response body decoded as text and [NetworkingException].
 *
 * @see [NetworkService.makeStringRequest]
 */
typealias NetworkServiceStringResponse = ApiResponse<String, String, NetworkingException>
