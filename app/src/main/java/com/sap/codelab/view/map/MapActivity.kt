package com.sap.codelab.view.map

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.sap.codelab.databinding.ActivityMapBinding
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

class MapActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMapBinding
    private lateinit var locationOverlay: MyLocationNewOverlay
    private var selectedPoint: GeoPoint? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Load map configuration
        Configuration.getInstance().load(applicationContext, getPreferences(MODE_PRIVATE))

        binding = ActivityMapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.mapView.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)

            // Default view
            locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(this@MapActivity), this)
            locationOverlay.enableMyLocation()
            overlays.add(locationOverlay)
        }

        // When first location is available, move camera there
        locationOverlay.runOnFirstFix {
            val myLocation = locationOverlay.myLocation
            if (myLocation != null) {
                val geoPoint = GeoPoint(myLocation.latitude, myLocation.longitude)
                runOnUiThread {
                    binding.mapView.controller.setZoom(15.0)
                    binding.mapView.controller.setCenter(geoPoint)
                }
            }
        }


        // Add tap listener using MapEventsOverlay
        val receiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                if (p != null) {
                    selectedPoint = p
                    // Remove previous marker
                    binding.mapView.overlays.removeIf { it is Marker }
                    val marker = Marker(binding.mapView).apply {
                        position = p
                        title = "Selected Location"
                    }
                    binding.mapView.overlays.add(marker)
                    binding.mapView.invalidate()
                }
                return true
            }

            override fun longPressHelper(p: GeoPoint?): Boolean {
                return false
            }
        }

        binding.mapView.overlays.add(MapEventsOverlay(receiver))


        binding.btnConfirm.setOnClickListener {
            confirmLocation()
        }
    }

    private fun confirmLocation() {
        if (selectedPoint != null) {
            val intent = intent.apply {
                putExtra("latitude", selectedPoint!!.latitude)
                putExtra("longitude", selectedPoint!!.longitude)
            }
            setResult(RESULT_OK, intent)
            finish()
        } else {
            Toast.makeText(this, "Please select a location", Toast.LENGTH_SHORT).show()
        }
    }
}