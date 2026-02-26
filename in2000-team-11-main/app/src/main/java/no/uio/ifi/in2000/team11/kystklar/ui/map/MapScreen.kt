package no.uio.ifi.in2000.team11.kystklar.ui.map

import android.content.Context
import androidx.preference.PreferenceManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import no.uio.ifi.in2000.team11.kystklar.data.ais.AisPosition
import no.uio.ifi.in2000.team11.kystklar.data.ais.getCoordinates
import no.uio.ifi.in2000.team11.kystklar.data.ais.getShipTypeIconResource
import no.uio.ifi.in2000.team11.kystklar.data.ais.getSpeed
import no.uio.ifi.in2000.team11.kystklar.data.ais.getTrueHeading
import no.uio.ifi.in2000.team11.kystklar.data.gribapi.GribWeatherType
import no.uio.ifi.in2000.team11.kystklar.ui.metalerts.MetalertsViewModel
import no.uio.ifi.in2000.team11.kystklar.ui.theme.Cream
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Overlay
import kotlin.math.abs

@Composable
fun MapScreen(
    mapViewModel: MapViewModel,
    metalertsViewModel: MetalertsViewModel,
    showLayerSelector: Boolean = false,
    initialLayer: GribWeatherType,
    showBoats: Boolean = false
) {
    val waveDataStateFlow by mapViewModel.waveData.collectAsState()
    val currentDataStateFlow by mapViewModel.currentData.collectAsState()
    val windDataStateFlow by mapViewModel.windData.collectAsState()
    val precipitationDataStateFlow by mapViewModel.precipitationData.collectAsState()

    val waveData by waveDataStateFlow.observeAsState(emptyList())
    val currentData by currentDataStateFlow.observeAsState(emptyList())
    val windData by windDataStateFlow.observeAsState(emptyList())
    val precipitationData by precipitationDataStateFlow.observeAsState(emptyList())

    val isLoading by mapViewModel.isLoading.collectAsState()
    val selectedLayer by mapViewModel.selectedLayer.collectAsState()
    val userLatitude by mapViewModel.userLatitude.collectAsState()
    val userLongitude by mapViewModel.userLongitude.collectAsState()
    val isFollowingUser by mapViewModel.isFollowingUser.collectAsState()
    val isJumping by mapViewModel.isJumping.collectAsState()
    val mapLatitude by mapViewModel.mapLatitude.collectAsState()
    val mapLongitude by mapViewModel.mapLongitude.collectAsState()
    val selectedLatitude by mapViewModel.selectedLatitude.collectAsState()
    val selectedLongitude by mapViewModel.selectedLongitude.collectAsState()
    val liveBoatPositions by mapViewModel.boatPositions.collectAsState()
    val isLoadingBoats by mapViewModel.isLoadingBoats.collectAsState()
    val context = LocalContext.current
    var rememberSelectedLayer by remember { mutableStateOf(selectedLayer) }
    var usingLayer by remember { mutableStateOf(selectedLayer) }
    var previousMapLatitude by remember { mutableDoubleStateOf(mapLatitude) }
    var previousMapLongitude by remember { mutableDoubleStateOf(mapLongitude) }
    var previousUsrLatitude by remember { mutableDoubleStateOf(userLatitude) }
    var previousUsrLongitude by remember { mutableDoubleStateOf(userLongitude) }
    var selectedShip by remember { mutableStateOf<AisPosition?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var zoomLevel by remember { mutableDoubleStateOf(mapViewModel.zoomLevel.value) }
    var showLayerDropdown by remember { mutableStateOf(false) }

    val warningOverlay = warningLayer(mapViewModel)

    LaunchedEffect(Unit) {
        Configuration.getInstance().load(
            context,
            PreferenceManager.getDefaultSharedPreferences(context)
        )
        Configuration.getInstance().userAgentValue = context.packageName
    }

    // If the position changes by the value of the threshold map refreshes
    LaunchedEffect(mapLatitude, mapLongitude) {
        if (!isFollowingUser && !isJumping) {
            val threshold = calculateDistanceThreshold(zoomLevel)
            val diffLat = abs(mapLatitude - previousMapLatitude)
            val diffLon = abs(mapLongitude - previousMapLongitude)

            if (diffLat >= threshold || diffLon >= threshold) {
                previousMapLatitude = mapLatitude
                previousMapLongitude = mapLongitude
                mapViewModel.refreshMapData()
            }
        }
    }

    LaunchedEffect(selectedLatitude, selectedLongitude) {
        // Will be replaced with OSMdroid controller.animateTo
    }

    LaunchedEffect(userLatitude, userLongitude, isFollowingUser) {
        val threshold = 0.05
        val diffUsrLat = abs(userLatitude - previousUsrLatitude)
        val diffUsrLon = abs(userLongitude - previousUsrLongitude)

        if (diffUsrLat >= threshold || diffUsrLon >= threshold) {
            previousUsrLatitude = userLatitude
            previousUsrLongitude = userLongitude
        }
    }

    LaunchedEffect(initialLayer) {
        if (initialLayer != GribWeatherType.NULL) {
            mapViewModel.selectLayer(initialLayer)
            rememberSelectedLayer = initialLayer
            usingLayer = initialLayer
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // OSM Map
        AndroidView(
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(zoomLevel)
                    controller.setCenter(GeoPoint(mapLatitude, mapLongitude))

                    addOpenSeaMapOverlay(ctx, this)

                    // Map event listeners
                    addMapListener(object : MapListener {
                        override fun onScroll(event: ScrollEvent?): Boolean {
                            val center = mapCenter
                            mapViewModel.updateCameraPosition(
                                GeoPoint(center.latitude, center.longitude)
                            )
                            return true
                        }

                        override fun onZoom(event: ZoomEvent?): Boolean {
                            zoomLevel = zoomLevelDouble
                            mapViewModel.updateZoomLevel(zoomLevelDouble)
                            return true
                        }
                    })
                }
            },
            update = { mapView ->
                if (isFollowingUser) {
                    mapView.controller.animateTo(GeoPoint(userLatitude, userLongitude))
                }

                val overlays = mapView.overlays
                val openSeaMapOverlay = overlays.find { overlay ->
                    overlay is org.osmdroid.views.overlay.TilesOverlay &&
                            overlay.toString().contains("OpenSeaMap")
                }
                overlays.clear()

                openSeaMapOverlay?.let { overlays.add(it) }

                val weatherOverlay = when (selectedLayer) {
                    GribWeatherType.WAVES -> createWaveOverlay(
                        context,
                        waveData,
                        zoomLevel,
                        selectedLatitude,
                        selectedLongitude
                    )

                    GribWeatherType.WIND -> createWindOverlay(
                        context,
                        windData,
                        zoomLevel,
                        selectedLatitude,
                        selectedLongitude
                    )

                    GribWeatherType.CURRENT -> createCurrentOverlay(
                        context,
                        currentData,
                        zoomLevel,
                        selectedLatitude,
                        selectedLongitude
                    )

                    GribWeatherType.PRECIPITATION -> createPrecipitationOverlay(
                        context,
                        precipitationData,
                        zoomLevel,
                        selectedLatitude,
                        selectedLongitude
                    )

                    else -> null
                }

                weatherOverlay?.let { overlays.add(it) }

                val overlaysToRemove = mapView.overlays.filterIsInstance<Overlay>().filter {
                    it.javaClass.name.contains("Warning")
                }
                mapView.overlays.removeAll(overlaysToRemove)

                overlays.add(warningOverlay)
                overlays.add(createMetalertsOverlay(context, metalertsViewModel))

                if (showBoats) {
                    addBoatMarkers(context, mapView, liveBoatPositions) { ship ->
                        selectedShip = ship
                        showDialog = true
                    }
                }

                addUserMarker(context, mapView, userLatitude, userLongitude, mapViewModel.userBearing.value)

                mapView.invalidate()
            },
            modifier = Modifier.fillMaxSize()
        )

        // Layer selector
        if (showLayerSelector) {
            FloatingActionButton(
                onClick = { showLayerDropdown = !showLayerDropdown },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
                    .size(56.dp),
                contentColor = colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Select layer",
                    tint = colorScheme.onPrimaryContainer
                )
            }

            if (showLayerDropdown) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 16.dp, bottom = 80.dp)
                        .background(
                            color = colorScheme.surface.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = colorScheme.outline,
                            shape = RoundedCornerShape(16.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp)
                    ) {
                        LayerDropdownItem(
                            text = "Bølger",
                            isSelected = selectedLayer == GribWeatherType.WAVES
                        ) {
                            mapViewModel.selectLayer(GribWeatherType.WAVES)
                            showLayerDropdown = false
                        }

                        LayerDropdownItem(
                            text = "Vind",
                            isSelected = selectedLayer == GribWeatherType.WIND
                        ) {
                            mapViewModel.selectLayer(GribWeatherType.WIND)
                            showLayerDropdown = false
                        }

                        LayerDropdownItem(
                            text = "Havstrøm",
                            isSelected = selectedLayer == GribWeatherType.CURRENT
                        ) {
                            mapViewModel.selectLayer(GribWeatherType.CURRENT)
                            showLayerDropdown = false
                        }

                        LayerDropdownItem(
                            text = "Nedbør",
                            isSelected = selectedLayer == GribWeatherType.PRECIPITATION
                        ) {
                            mapViewModel.selectLayer(GribWeatherType.PRECIPITATION)
                            showLayerDropdown = false
                        }
                    }
                }
            }
        }

        // Loading indicator
        if (isLoading || isLoadingBoats) {
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(50.dp)
            )
        }

        // User location button
        FloatingActionButton(
            onClick = {
                mapViewModel.toggleUserFollowing()
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .size(56.dp),
            containerColor = if (isFollowingUser) colorScheme.primary else Cream
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "My Location",
                tint = if (isFollowingUser) colorScheme.onPrimary else colorScheme.onSurface
            )
        }
    }

    if (showDialog && selectedShip != null) {
        ShipInfoDialog(
            ship = selectedShip!!,
            onDismiss = { showDialog = false }
        )
    }
}

// Helper function to add boat markers to the map with different icons
fun addBoatMarkers(
    context: Context,
    mapView: MapView,
    boats: List<AisPosition>,
    onMarkerClick: (AisPosition) -> Unit
) {
    boats.forEach { boat ->
        if (boat.latitude != null && boat.longitude != null) {
            val marker = Marker(mapView).apply {
                position = GeoPoint(boat.latitude, boat.longitude)
                title = boat.name ?: "Unknown Vessel"
                snippet = "MMSI: ${boat.mmsi}"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

                val iconResId = getShipTypeIconResource(boat.shipType)
                icon = androidx.core.content.ContextCompat.getDrawable(context, iconResId)

                // Heading
                val heading = boat.getTrueHeading() ?: boat.courseOverGround?.toInt()
                if (heading != null && heading > 0) {
                    rotation = heading.toFloat()
                }

                setOnMarkerClickListener { _, _ ->
                    onMarkerClick(boat)
                    true
                }
            }
            mapView.overlays.add(marker)
        }
    }
}

// Helper function to get ship type name
fun getShipTypeName(shipType: Int?): String {
    return when (shipType) {
        30 -> "Fishing"
        31, 32 -> "Tug"
        36, 37 -> "Yacht"
        60, 61, 62, 63, 64, 65, 66, 67, 68, 69 -> "Passenger"
        70, 71, 72, 73, 74, 75, 76, 77, 78, 79 -> "Cargo"
        80, 81, 82, 83, 84, 85, 86, 87, 88, 89 -> "Tanker"
        else -> "Other"
    }
}

// Create ShipInfoDialog component
@Composable
fun ShipInfoDialog(ship: AisPosition, onDismiss: () -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = ship.name ?: "Unknown ship")
        },
        text = {
            Column {
                Text("MMSI: ${ship.mmsi ?: "N/A"}")
                Text("Position: ${ship.getCoordinates()}")
                Text("Speed: ${ship.getSpeed()} knots")
                Text("Course: ${ship.courseOverGround ?: "N/A"}")
                Text("Ship type: ${getShipTypeName(ship.shipType)}")
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

fun addOpenSeaMapOverlay(context: Context, mapView: MapView) {
    val openSeaMapTileSource = org.osmdroid.tileprovider.tilesource.XYTileSource(
        "OpenSeaMap",
        0, 18, 256, ".png",
        arrayOf("https://tiles.openseamap.org/seamark/"),
        "© OpenSeaMap contributors"
    )

    val openSeaMapProvider =
        org.osmdroid.tileprovider.MapTileProviderBasic(context, openSeaMapTileSource)
    val openSeaMapOverlay = org.osmdroid.views.overlay.TilesOverlay(openSeaMapProvider, context)
    openSeaMapOverlay.setColorFilter(null)

    mapView.overlays.add(openSeaMapOverlay)
    mapView.invalidate()
}

@Composable
fun LayerDropdownItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        color = if (isSelected) colorScheme.primaryContainer else colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            ),
            color = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurface,
            modifier = Modifier.padding(12.dp)
        )
    }
}

private fun addUserMarker(context: Context, mapView: MapView, latitude: Double, longitude: Double, bearing: Float) {
    val existingUserMarkers = mapView.overlays.filterIsInstance<Marker>().filter {
        it.id == "user_marker"
    }
    mapView.overlays.removeAll(existingUserMarkers)

    val userMarker = Marker(mapView).apply {
        position = GeoPoint(latitude, longitude)
        id = "user_marker"
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
        icon = androidx.core.content.ContextCompat.getDrawable(context,
            no.uio.ifi.in2000.team11.kystklar.R.drawable.kayak_icon)
        rotation = bearing
        infoWindow = null
    }

    mapView.overlays.add(userMarker)
}