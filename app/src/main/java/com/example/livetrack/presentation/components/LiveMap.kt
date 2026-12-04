
package com.example.livetrack.presentation.components

import android.location.Location
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

private const val MAP_STYLE_URL =
    "https://tiles.openfreemap.org/styles/liberty"

private const val ROUTE_SOURCE_ID = "route-source"
private const val ROUTE_LAYER_ID = "route-layer"

@Composable
fun LiveMap(
    modifier: Modifier = Modifier,
    latitude: Double? = null,
    longitude: Double? = null,
    locations: List<Location> = emptyList(),
    followLocation: Boolean = true
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var map by remember {
        mutableStateOf<MapLibreMap?>(null)
    }

    var marker by remember {
        mutableStateOf<Marker?>(null)
    }

    var routeSource by remember {
        mutableStateOf<GeoJsonSource?>(null)
    }

    var hasCenteredOnLocation by remember {
        mutableStateOf(false)
    }

    val mapView = remember {
        MapLibre.getInstance(context.applicationContext)

        MapView(context).apply {
            onCreate(null)
        }
    }

    // Map lifecycle management
    DisposableEffect(lifecycleOwner, mapView) {

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    // Initialize map and route layer
    LaunchedEffect(mapView) {

        mapView.getMapAsync { mapLibreMap ->

            mapLibreMap.setStyle(
                Style.Builder().fromUri(MAP_STYLE_URL)
            ) { style ->

                mapLibreMap.cameraPosition =
                    CameraPosition.Builder()
                        .target(LatLng(20.5937, 78.9629))
                        .zoom(4.5)
                        .build()

                val source = GeoJsonSource(
                    ROUTE_SOURCE_ID,
                    FeatureCollection.fromFeatures(emptyArray<Feature>())
                )

                style.addSource(source)

                val routeLayer = LineLayer(
                    ROUTE_LAYER_ID,
                    ROUTE_SOURCE_ID
                ).withProperties(
                    PropertyFactory.lineColor("#2563EB"),
                    PropertyFactory.lineWidth(5f)
                )

                style.addLayer(routeLayer)

                routeSource = source
                map = mapLibreMap
            }
        }
    }

    // Update current location marker
    LaunchedEffect(map, latitude, longitude, followLocation) {

        val currentMap = map ?: return@LaunchedEffect

        if (latitude == null || longitude == null) {
            return@LaunchedEffect
        }

        val position = LatLng(latitude, longitude)

        if (marker == null) {
            marker = currentMap.addMarker(
                MarkerOptions()
                    .position(position)
                    .title("Current Location")
            )
        } else {
            marker?.position = position
        }

        if (followLocation) {

            if (!hasCenteredOnLocation) {
                currentMap.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        position,
                        16.0
                    )
                )

                hasCenteredOnLocation = true

            } else {
                currentMap.moveCamera(
                    CameraUpdateFactory.newLatLng(position)
                )
            }
        }
    }

    // Update route line
    LaunchedEffect(routeSource, locations) {

        val source = routeSource ?: return@LaunchedEffect

        if (locations.size < 2) {
            source.setGeoJson(
                FeatureCollection.fromFeatures(emptyArray<Feature>())
            )
            return@LaunchedEffect
        }

        val coordinates = locations.map { location ->
            Point.fromLngLat(
                location.longitude,
                location.latitude
            )
        }

        val lineString = LineString.fromLngLats(coordinates)

        source.setGeoJson(
            Feature.fromGeometry(lineString)
        )
    }

    Box(modifier = modifier) {

        AndroidView(
            factory = { mapView },
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                shadowElevation = 4.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                IconButton(
                    onClick = {
                        map?.animateCamera(
                            CameraUpdateFactory.zoomIn()
                        )
                    },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Zoom in"
                    )
                }
            }

            Surface(
                shape = CircleShape,
                shadowElevation = 4.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                IconButton(
                    onClick = {
                        map?.animateCamera(
                            CameraUpdateFactory.zoomOut()
                        )
                    },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Zoom out"
                    )
                }
            }
        }
    }
}
