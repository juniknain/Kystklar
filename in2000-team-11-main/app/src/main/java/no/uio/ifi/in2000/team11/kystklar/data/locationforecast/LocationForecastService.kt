package no.uio.ifi.in2000.team11.kystklar.data.locationforecast

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface LocationForecastService {
    @GET("weatherapi/locationforecast/2.0/complete")
    suspend fun getForecast(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double
    ): Response<LocationForecastResponse>
}