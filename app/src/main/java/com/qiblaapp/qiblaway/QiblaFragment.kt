package com.qiblaapp.qiblaway

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.RotateAnimation
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.qiblaapp.qiblaway.databinding.FragmentQiblaBinding
import kotlin.math.*

class QiblaFragment : Fragment() {

    private var _binding: FragmentQiblaBinding? = null
    private val binding get() = _binding!!

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private val makkahLat = 21.4225
    private val makkahLon = 39.8262

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            getLocationAndShowQibla()
        } else {
            showPermissionError()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentQiblaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        checkPermissionAndLoad()
        binding.btnGrantPermission.setOnClickListener {
            checkPermissionAndLoad()
        }
    }

    private fun checkPermissionAndLoad() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            getLocationAndShowQibla()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun getLocationAndShowQibla() {
        binding.permissionLayout.visibility = View.GONE
        binding.qiblaInfoLayout.visibility = View.VISIBLE
        binding.tvQiblaStatus.text = "Locating you..."

        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                val lat = location?.latitude ?: 33.6007
                val lon = location?.longitude ?: 73.0679

                val qiblaAngle = calculateQiblaAngle(lat, lon)
                val distance = calculateDistance(lat, lon)

                showQiblaInfo(qiblaAngle, distance, lat, lon)
            }
        } catch (e: SecurityException) {
            showPermissionError()
        }
    }

    private fun calculateQiblaAngle(userLat: Double, userLon: Double): Float {
        val lat1 = Math.toRadians(userLat)
        val lat2 = Math.toRadians(makkahLat)
        val deltaLon = Math.toRadians(makkahLon - userLon)
        val x = sin(deltaLon) * cos(lat2)
        val y = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(deltaLon)
        val bearing = Math.toDegrees(atan2(x, y)).toFloat()
        return (bearing + 360) % 360
    }

    private fun calculateDistance(userLat: Double, userLon: Double): Double {
        val R = 6371.0
        val lat1 = Math.toRadians(userLat)
        val lat2 = Math.toRadians(makkahLat)
        val deltaLat = Math.toRadians(makkahLat - userLat)
        val deltaLon = Math.toRadians(makkahLon - userLon)
        val a = sin(deltaLat / 2).pow(2) +
                cos(lat1) * cos(lat2) * sin(deltaLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return R * c
    }

    private fun showQiblaInfo(angle: Float, distance: Double, lat: Double, lon: Double) {
        binding.tvQiblaStatus.text = "Qibla Found"
        binding.tvQiblaAngle.text = "${angle.toInt()}°"
        binding.tvQiblaDescription.text = getDirectionDescription(angle)
        binding.tvDistance.text = String.format("%.0f km from Makkah", distance)
        binding.tvLocation.text = String.format("Your location: %.4f, %.4f", lat, lon)

        // Animate arrow to qibla direction
        val anim = RotateAnimation(
            0f, angle,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 1000
            fillAfter = true
        }
        binding.ivQiblaArrow.startAnimation(anim)
    }

    private fun getDirectionDescription(angle: Float): String {
        return when {
            angle < 22.5 || angle >= 337.5 -> "Face North ↑"
            angle < 67.5 -> "Face North-East ↗"
            angle < 112.5 -> "Face East →"
            angle < 157.5 -> "Face South-East ↘"
            angle < 202.5 -> "Face South ↓"
            angle < 247.5 -> "Face South-West ↙"
            angle < 292.5 -> "Face West ←"
            else -> "Face North-West ↖"
        }
    }

    private fun showPermissionError() {
        binding.permissionLayout.visibility = View.VISIBLE
        binding.qiblaInfoLayout.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}