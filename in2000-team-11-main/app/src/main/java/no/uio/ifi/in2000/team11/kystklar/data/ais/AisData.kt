package no.uio.ifi.in2000.team11.kystklar.data.ais

data class AisData(
    val type: String?,
    val messageType: Int?,
    val mmsi: Int?,
    val msgtime: String?,
    val dimensionA: Int?,
    val dimensionB: Int?,
    val dimensionC: Int?,
    val dimensionD: Int?,
    val typeOfAidsToNavigation: Int?,
    val latitude: Double?,
    val longitude: Double?,
    val name: String?,
    val typeOfElectronicFixingDevice: Int?
)