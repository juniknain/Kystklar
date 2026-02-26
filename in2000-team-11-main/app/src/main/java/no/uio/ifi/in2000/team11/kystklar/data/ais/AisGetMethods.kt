package no.uio.ifi.in2000.team11.kystklar.data.ais

import no.uio.ifi.in2000.team11.kystklar.ui.map.formatCoordinates

// Get the boat's unique ID (mmsi).
fun AisPosition.getMmsi(): Int {
    return this.mmsi ?: throw IllegalStateException("MMSI is missing!")
}

fun AisPosition.getSpeed(): Double {
    val speed = this.speedOverGround
    if (speed == null || speed <= 0) {
        return 0.0
    }
    return speed
}

fun AisPosition.getTrueHeading(): Int? {
    return this.trueHeading
}

fun AisPosition.getCoordinates(): String {
    return formatCoordinates(
        latitude!!,
        longitude!!
    )
}

fun getShipTypeIconResource(shipType: Int?): Int {
    return when (shipType) {
        30 -> no.uio.ifi.in2000.team11.kystklar.R.drawable.ic_fishing_boat
        31, 32 -> no.uio.ifi.in2000.team11.kystklar.R.drawable.ic_towing_boat
        34 -> no.uio.ifi.in2000.team11.kystklar.R.drawable.ic_dive_ship
        35 -> no.uio.ifi.in2000.team11.kystklar.R.drawable.ic_military_boat
        40, in 41..49 -> no.uio.ifi.in2000.team11.kystklar.R.drawable.ic_high_speed_craft
        50 -> no.uio.ifi.in2000.team11.kystklar.R.drawable.ic_other_ship
        51 -> no.uio.ifi.in2000.team11.kystklar.R.drawable.ic_rescue_ship
        55 -> no.uio.ifi.in2000.team11.kystklar.R.drawable.ic_police_boat
        58 -> no.uio.ifi.in2000.team11.kystklar.R.drawable.ic_ambulance_ship
        60, in 61..69 -> no.uio.ifi.in2000.team11.kystklar.R.drawable.ic_passenger_ship
        70, in 71..79 -> no.uio.ifi.in2000.team11.kystklar.R.drawable.ic_cargo_ship
        80, in 81..89 -> no.uio.ifi.in2000.team11.kystklar.R.drawable.ic_tanker_ship
        90, in 91..99 -> no.uio.ifi.in2000.team11.kystklar.R.drawable.ic_other_ship
        else -> no.uio.ifi.in2000.team11.kystklar.R.drawable.ic_other_ship
    }
}

fun getShipTypeIconName(shipType: Int?): String? {
    if (shipType == null) {
        return null
    }
    return when (shipType) {
        30 -> "ic_fishing_boat"
        31, 32 -> "ic_towing_boat"
        34 -> "ic_dive_ship"
        35 -> "ic_military_boat"
        40, in 41..49 -> "ic_high_speed_craft"
        50 -> "ic_pilot_vessel"
        51 -> "ic_rescue_ship"
        55 -> "ic_police_boat"
        58 -> "ic_ambulance_boat"
        60, in 61..69 -> "ic_passenger_ship"
        70, in 71..79 -> "ic_cargo_ship"
        80, in 81..89 -> "ic_tanker_ship"
        90, in 91..99 -> "ic_other_ship"
        else -> "ic_other_ship"
    }
}

fun getShipTypeDescription(shipType: Int?): String {
    if (shipType == null) {
        return "Ikke tilgjengelig"
    }
    return when (shipType) {
        0 -> "Ikke tilgjengelig"
        in 1..19 -> "Reservert"
        20 -> "Ekranoplan"
        21 -> "Ekranoplan, Farlig A"
        22 -> "Ekranoplan, Farlig B"
        23 -> "Ekranoplan, Farlig C"
        24 -> "Ekranoplan, Farlig D"
        in 25..29 -> "Ekranoplan, Reservert"
        30 -> "Fiskefartøy"
        31 -> "Taubåt"
        32 -> "Taubåt: lengde over 200m eller bredde over 25m"
        33 -> "Mudring eller undervannsoperasjon"
        34 -> "Dykkefartøy"
        35 -> "Militærfartøy"
        36 -> "Seiling"
        37 -> "Fritidsbåt"
        38, 39 -> "Reservert"
        40 -> "Høyfartsfartøy"
        41 -> "Høyfartsfartøy, Farlig A"
        42 -> "Høyfartsfartøy, Farlig B"
        43 -> "Høyfartsfartøy, Farlig C"
        44 -> "Høyfartsfartøy, Farlig D"
        in 45..48 -> "Høyfartsfartøy, Reservert"
        49 -> "Høyfartsfartøy"
        50 -> "Pilotfartøy"
        51 -> "Redningsskøyte" // SAR
        52 -> "Slepebåt"
        53 -> "Havneanbud"
        54 -> "Antiforurensning"
        55 -> "Politibåt"
        56, 57 -> "Spare - Local Vessel"
        58 -> "Ambulansebåt"
        59 -> "Ikke-stridende skip"
        60 -> "Passasjerfartøy"
        61 -> "Passasjerfartøy, Farlig A"
        62 -> "Passasjerfartøy, Farlig B"
        63 -> "Passasjerfartøy, Farlig C"
        64 -> "Passasjerfartøy, Farlig D"
        in 65..68 -> "Passasjerfartøy, Reservert"
        69 -> "Passasjerfartøy"
        70 -> "Fraktefartøy"
        71 -> "Fraktefartøy, Farlig A"
        72 -> "Fraktefartøy, Farlig B"
        73 -> "Fraktefartøy, Farlig C"
        74 -> "Fraktefartøy, Farlig D"
        in 75..78 -> "Fraktefartøy, Reservert"
        79 -> "Fraktefartøy"
        80 -> "Tankskip"
        81 -> "Tankskip, Farlig A"
        82 -> "Tankskip, Farlig B"
        83 -> "Tankskip, Farlig C"
        84 -> "Tankskip, Farlig D"
        in 85..88 -> "Tankskip, Reservert"
        89 -> "Tankskip"
        90 -> "Annen fartøytype"
        91 -> "Annen fartøytype, Farlig A"
        92 -> "Annen fartøytype, Farlig B"
        93 -> "Annen fartøytype, Farlig C"
        94 -> "Annen fartøytype, Farlig D"
        in 95..98 -> "Annen fartøytype, Reservert"
        99 -> "Annen fartøytype"
        else -> "Ikke tilgjengelig"
    }
}