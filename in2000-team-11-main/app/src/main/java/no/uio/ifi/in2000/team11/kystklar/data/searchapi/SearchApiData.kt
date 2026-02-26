package no.uio.ifi.in2000.team11.kystklar.data.searchapi

// This search API is in Norwegian, so the variable names contains non-ascii symbols
data class SearchApiData(
    val metadata: Metadata,
    val navn: List<Sok>
)

data class Metadata(
    val side: Int,
    val sokeStreng: String,
    val totaltAntallTreff: Int,
    val treffPerSide: Int,
    val utkoordsys: Int,
    val viserFra: Int,
    val viserTil: Int
)

data class Sok(
    val fylker: List<Fylker>,
    val kommuner: List<Kommuner>,
    val navneobjekttype: String,
    val geojson: GeoJson?,
    val oppdateringsdato: String?,
    val representasjonspunkt: RepresentasjonsPunkt,
    val stedsnavn: List<SkrivemateJson>?,
    val stedsnummer: Int,
    val stedstatus: String
)

data class GeoJson(
    val geometry: GeoJsonCoords
)

data class GeoJsonCoords(
    val coordinates: List<Any>,
    val type: String
)

data class RepresentasjonsPunkt(
    val koordsys: Int,
    val nord: Double,
    val øst: Double
)

data class SkrivemateJson(
    val navnestatus: String,
    val skrivemåte: String,
    val skrivemåtestatus: String,
    val språk: String,
    val stedsnavnnummer: Int
)

data class Fylker(
    val fylkesnavn: String,
    val fylkesnummer: String
)

data class Kommuner(
    val kommunenavn: String,
    val kommunenummer: String
)