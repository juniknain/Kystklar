package no.uio.ifi.in2000.team11.kystklar.data.metalerts

import retrofit2.Response
import retrofit2.http.GET

interface MetalertsService {
    @GET("weatherapi/metalerts/2.0/current.json")
    suspend fun getCurrentAlerts(): Response<MetalertsResponse>
}