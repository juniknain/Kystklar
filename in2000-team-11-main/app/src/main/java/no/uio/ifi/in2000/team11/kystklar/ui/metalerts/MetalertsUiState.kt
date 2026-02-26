package no.uio.ifi.in2000.team11.kystklar.ui.metalerts

data class MetalertsUiState(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val severity: String = "",
    val area: String = "",
    val eventAwarenessName: String = "",
    val instruction: String = "",
    val riskMatrixColor: String = "",
    val event: String = "",
)
