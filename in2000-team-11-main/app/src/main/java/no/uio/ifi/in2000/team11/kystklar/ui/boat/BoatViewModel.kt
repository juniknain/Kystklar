package no.uio.ifi.in2000.team11.kystklar.ui.boat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import no.uio.ifi.in2000.team11.kystklar.data.ais.AisRepository

class BoatViewModel : ViewModel() {
    private val repository = AisRepository()
    val error: StateFlow<String?> = repository.error

    init {
        refreshAisData()
    }

    fun refreshAisData() {
        viewModelScope.launch {
            repository.refreshAisData()
        }
    }
}