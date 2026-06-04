package com.qiblaapp.qiblaway

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.qiblaapp.qiblaway.databinding.FragmentPrayerTimesBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.*

class PrayerTimesFragment : Fragment() {

    private var _binding: FragmentPrayerTimesBinding? = null
    private val binding get() = _binding!!

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    // Prayer times stored as Calendar objects
    private var fajrTime: Calendar? = null
    private var sunriseTime: Calendar? = null
    private var dhuhrTime: Calendar? = null
    private var asrTime: Calendar? = null
    private var maghribTime: Calendar? = null
    private var ishaTime: Calendar? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            getLocationAndLoadPrayerTimes()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPrayerTimesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        createNotificationChannel()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        checkPermissionAndLoad()
        setupAlarmButtons()
    }

    private fun checkPermissionAndLoad() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            getLocationAndLoadPrayerTimes()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun getLocationAndLoadPrayerTimes() {
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    calculatePrayerTimes(location.latitude, location.longitude)
                } else {
                    // Default: Rawalpindi
                    calculatePrayerTimes(33.6007, 73.0679)
                }
            }
        } catch (e: SecurityException) {
            calculatePrayerTimes(33.6007, 73.0679)
        }
    }

    // Pure math prayer time calculation (Karachi method)
    private fun calculatePrayerTimes(lat: Double, lon: Double) {
        val now = Calendar.getInstance()
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH) + 1
        val day = now.get(Calendar.DAY_OF_MONTH)

        val timezone = now.timeZone.getOffset(now.timeInMillis) / 3600000.0

        // Julian date
        val jd = julianDate(year, month, day)

        // Sun calculations
        val d = jd - 2451545.0
        val g = (357.529 + 0.98560028 * d) % 360
        val q = (280.459 + 0.98564736 * d) % 360
        val l = (q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g))) % 360
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cos(Math.toRadians(e)) * sin(Math.toRadians(l)), cos(Math.toRadians(l)))) / 15.0
        val decl = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))
        val eqt = q / 15.0 - normalizeHour(ra)
        val transit = 12.0 + timezone - lon / 15.0 - eqt

        // Prayer angles (Karachi method)
        val fajrAngle = 18.0
        val ishaAngle = 18.0
        val asrFactor = 1.0 // Hanafi = 2.0

        // Hour angle calculations
        val fajrHA = hourAngle(fajrAngle, lat, decl)
        val sunriseHA = hourAngle(0.833, lat, decl)
        val asrHA = asrHourAngle(asrFactor, lat, decl)
        val ishaHA = hourAngle(ishaAngle, lat, decl)

        val fajr    = transit - fajrHA
        val sunrise = transit - sunriseHA
        val dhuhr   = transit + 0.0
        val asr     = transit + asrHA
        val maghrib = transit + sunriseHA
        val isha    = transit + ishaHA

        // Store as Calendar
        fajrTime    = toCalendar(fajr)
        sunriseTime = toCalendar(sunrise)
        dhuhrTime   = toCalendar(dhuhr)
        asrTime     = toCalendar(asr)
        maghribTime = toCalendar(maghrib)
        ishaTime    = toCalendar(isha)

        updateUI()
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) { y--; m += 12 }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun hourAngle(angle: Double, lat: Double, decl: Double): Double {
        val latR  = Math.toRadians(lat)
        val declR = Math.toRadians(decl)
        val angR  = Math.toRadians(angle)
        val cosHA = (-sin(angR) - sin(latR) * sin(declR)) / (cos(latR) * cos(declR))
        if (cosHA < -1.0 || cosHA > 1.0) return 0.0
        return Math.toDegrees(acos(cosHA)) / 15.0
    }

    private fun asrHourAngle(factor: Double, lat: Double, decl: Double): Double {
        val latR  = Math.toRadians(lat)
        val declR = Math.toRadians(decl)
        val angle = -Math.toDegrees(atan(1.0 / (factor + tan(abs(latR - declR)))))
        return hourAngle(angle, lat, decl)
    }

    private fun normalizeHour(h: Double): Double {
        var result = h % 24.0
        if (result < 0) result += 24.0
        return result
    }

    private fun toCalendar(hours: Double): Calendar {
        val cal = Calendar.getInstance()
        val h = normalizeHour(hours)
        cal.set(Calendar.HOUR_OF_DAY, h.toInt())
        cal.set(Calendar.MINUTE, ((h - h.toInt()) * 60).toInt())
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal
    }

    private fun updateUI() {
        binding.tvFajrTime.text    = timeFormat.format(fajrTime!!.time)
        binding.tvSunriseTime.text = timeFormat.format(sunriseTime!!.time)
        binding.tvDhuhrTime.text   = timeFormat.format(dhuhrTime!!.time)
        binding.tvAsrTime.text     = timeFormat.format(asrTime!!.time)
        binding.tvMaghribTime.text = timeFormat.format(maghribTime!!.time)
        binding.tvIshaTime.text    = timeFormat.format(ishaTime!!.time)

        binding.progressBar.visibility = View.GONE
        binding.prayerTimesLayout.visibility = View.VISIBLE

        updateNextPrayer()
    }

    private fun updateNextPrayer() {
        val now = Date()
        val prayers = listOf(
            Pair("Fajr",    fajrTime),
            Pair("Dhuhr",   dhuhrTime),
            Pair("Asr",     asrTime),
            Pair("Maghrib", maghribTime),
            Pair("Isha",    ishaTime)
        )

        var nextName = "Fajr"
        var nextDate = fajrTime!!.time

        for ((name, cal) in prayers) {
            if (cal != null && now.before(cal.time)) {
                nextName = name
                nextDate = cal.time
                break
            }
        }

        binding.tvNextPrayerName.text = nextName
        binding.tvNextPrayerTime.text = timeFormat.format(nextDate)

        val diff    = nextDate.time - now.time
        val hours   = (diff / (1000 * 60 * 60)) % 24
        val minutes = (diff / (1000 * 60)) % 60
        binding.tvTimeRemaining.text = "${hours}h ${minutes}m remaining"
    }

    private fun setupAlarmButtons() {
        binding.switchFajr.setOnCheckedChangeListener    { _, c -> handleAlarm("Fajr",    c, fajrTime) }
        binding.switchDhuhr.setOnCheckedChangeListener   { _, c -> handleAlarm("Dhuhr",   c, dhuhrTime) }
        binding.switchAsr.setOnCheckedChangeListener     { _, c -> handleAlarm("Asr",     c, asrTime) }
        binding.switchMaghrib.setOnCheckedChangeListener { _, c -> handleAlarm("Maghrib", c, maghribTime) }
        binding.switchIsha.setOnCheckedChangeListener    { _, c -> handleAlarm("Isha",    c, ishaTime) }
    }

    private fun handleAlarm(prayerName: String, enable: Boolean, cal: Calendar?) {
        cal ?: return
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), AlarmReceiver::class.java).apply {
            putExtra("prayer_name", prayerName)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            prayerName.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (enable) {
            if (cal.timeInMillis > System.currentTimeMillis()) {
                try {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        cal.timeInMillis,
                        pendingIntent
                    )
                } catch (e: SecurityException) {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        cal.timeInMillis,
                        pendingIntent
                    )
                }
            }
        } else {
            alarmManager.cancel(pendingIntent)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "prayer_channel",
                "Prayer Time Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for prayer times"
                enableVibration(true)
            }
            val nm = requireContext().getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}