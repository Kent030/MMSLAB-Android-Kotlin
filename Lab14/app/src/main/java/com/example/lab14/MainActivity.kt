package com.example.lab14

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private var googleMap: GoogleMap? = null

    // 使用現代化 Activity Result API 取代過時的 onRequestPermissionsResult
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            googleMap?.let { enableUserLocation(it) }
        } else {
            Toast.makeText(
                this,
                "未授權定位權限，僅顯示預設地標與路線",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        loadMap()
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        setupMarkersAndRoute(map)
        enableUserLocation(map)
    }

    private fun setupMarkersAndRoute(map: GoogleMap) {
        val taipei101 = LatLng(25.033611, 121.565000)
        val midPoint = LatLng(25.032435, 121.534905)
        val taipeiStation = LatLng(25.047924, 121.517081)

        // 使用清單搭配獨立 MarkerOptions 物件建立標記，避免重複修改同一物件
        val landmarks = listOf(
            "台北101" to taipei101,
            "台北車站" to taipeiStation
        )
        landmarks.forEach { (title, position) ->
            map.addMarker(
                MarkerOptions()
                    .position(position)
                    .title(title)
                    .draggable(true)
            )
        }

        // 繪製藍色路線
        val polylineOptions = PolylineOptions().apply {
            add(taipei101, midPoint, taipeiStation)
            color(Color.BLUE)
            width(10f)
        }
        map.addPolyline(polylineOptions)

        // 移動視角至台北中心區域
        map.moveCamera(
            CameraUpdateFactory.newLatLngZoom(LatLng(25.035, 121.54), 13f)
        )
    }

    private fun enableUserLocation(map: GoogleMap) {
        val hasFineLocation = ActivityCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarseLocation = ActivityCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        // 相容 Android 12+ 僅授權「概略位置」的情境，只要具備任一定位權限即可啟用
        if (hasFineLocation || hasCoarseLocation) {
            map.isMyLocationEnabled = true
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun loadMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
    }
}
