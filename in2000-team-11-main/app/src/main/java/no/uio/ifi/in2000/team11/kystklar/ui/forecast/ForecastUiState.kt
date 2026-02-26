package no.uio.ifi.in2000.team11.kystklar.ui.forecast

import no.uio.ifi.in2000.team11.kystklar.data.gribapi.GribLocationArea
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.CurrentDataPoint
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.WaveDataPoint
import no.uio.ifi.in2000.team11.kystklar.data.gribdata.WindDataPoint

data class ForecastUiState(
    val airTemperature: Double? = null,
    val waterTemperature: Double? = null,
    val windGust: Double? = null,
    val precipitation: Double? = null,
    val closestWind: WindDataPoint? = null,
    val closestWave: WaveDataPoint? = null,
    val closestCurrent: CurrentDataPoint? = null,
    val area: GribLocationArea = GribLocationArea.OSLOFJORD,
    val conditionsMet: Int = 0,
    val isLoading: Boolean = false
)