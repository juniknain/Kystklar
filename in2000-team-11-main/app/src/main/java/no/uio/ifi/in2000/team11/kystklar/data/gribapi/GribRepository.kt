package no.uio.ifi.in2000.team11.kystklar.data.gribapi

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.CurrentDataPoint
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.PrecipitationDataPoint
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.WaveDataPoint
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.WindDataPoint
import java.lang.ref.WeakReference

class GribRepository internal constructor(context: Context) {
    private val contextRef = WeakReference(context.applicationContext)
    private val gribService by lazy { GribService(contextRef.get()!!) }
    private val gribExtractor by lazy { GribExtractor(gribService) }

    private val weatherParser by lazy { GribWeatherParser(gribExtractor) }
    private val currentParser by lazy { GribCurrentParser(gribExtractor) }
    private val waveParser by lazy { GribWaveParser(gribExtractor) }

    private val _windData = MutableLiveData<List<WindDataPoint>>()
    private val _waveData = MutableLiveData<List<WaveDataPoint>>()
    private val _currentData = MutableLiveData<List<CurrentDataPoint>>()
    private val _precipitationData = MutableLiveData<List<PrecipitationDataPoint>>()

    val windData: LiveData<List<WindDataPoint>> = _windData
    val waveData: LiveData<List<WaveDataPoint>> = _waveData
    val currentData: LiveData<List<CurrentDataPoint>> = _currentData
    val precipitationData: LiveData<List<PrecipitationDataPoint>> = _precipitationData

    suspend fun fetchDataFor(weatherType: GribWeatherType, area: GribLocationArea) {
        val areaString = when (area) {
            GribLocationArea.OSLOFJORD -> "oslofjord"
            GribLocationArea.SKAGERRAK -> "skagerrak"
            GribLocationArea.SORLANDET -> "sorlandet"
            GribLocationArea.WEST_NORWAY -> "west_norway"
            GribLocationArea.TROMS_FINNMARK -> "troms-finnmark"
            GribLocationArea.NORDLAND -> "nordland"
        }

        when (weatherType) {
            GribWeatherType.WIND -> _windData.value = weatherParser.getWind(areaString)
            GribWeatherType.PRECIPITATION -> _precipitationData.value =
                weatherParser.getPrecipitation(areaString)
            GribWeatherType.WAVES -> _waveData.value = waveParser.getWaves(areaString)
            GribWeatherType.CURRENT -> _currentData.value = currentParser.getCurrent(areaString)
            GribWeatherType.NULL -> {}
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: GribRepository? = null

        fun getInstance(context: Context): GribRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: GribRepository(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
}