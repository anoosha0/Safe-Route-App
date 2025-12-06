package com.example.saferoute

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.saferoute.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val permissionCode = 100
    private var isSirenOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        requestAllPermissions()
        checkAccessibilityService()

        binding.sosButton.setOnClickListener {
            startService(Intent(this, SOSService::class.java))
        }

        binding.liveLocationButton.setOnClickListener {
            val locationHelper = LocationHelper(this)
            val location = locationHelper.getLocation()
            if (location != null) {
                val gmmIntentUri = Uri.parse("geo:${location.latitude},${location.longitude}")
                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                mapIntent.setPackage("com.google.android.apps.maps")
                startActivity(mapIntent)
            } else {
                Toast.makeText(this, "Could not get location", Toast.LENGTH_SHORT).show()
            }
        }

        binding.fakeCallButton.setOnClickListener {
            startActivity(Intent(this, FakeCallActivity::class.java))
        }

        binding.settingsButton.setOnClickListener {
            startActivity(Intent(this, TrustedContactsActivity::class.java))
        }

        binding.sirenButton.setOnClickListener {
            if (isSirenOn) {
                stopService(Intent(this, SirenService::class.java))
                binding.sirenButton.text = "Siren"
                Toast.makeText(this, "Siren Deactivated", Toast.LENGTH_SHORT).show()
            } else {
                startService(Intent(this, SirenService::class.java))
                binding.sirenButton.text = "Stop Siren"
                Toast.makeText(this, "Siren Activated", Toast.LENGTH_SHORT).show()
            }
            isSirenOn = !isSirenOn
        }
    }

    private fun checkAccessibilityService() {
        if (!isAccessibilityServiceEnabled(this, VolumeKeyAccessibilityService::class.java)) {
            AlertDialog.Builder(this)
                .setTitle("Accessibility Service Required")
                .setMessage("To use the volume button long-press feature, you need to enable the accessibility service for this app. This will allow the app to detect when the volume button is held down, even when the app is in the background.")
                .setPositiveButton("Enable") { _, _ ->
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun isAccessibilityServiceEnabled(context: Context, service: Class<*>): Boolean {
        val expectedComponentName = service.name
        val enabledServicesSetting =
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        if (enabledServicesSetting != null) {
            val colonSplitter = TextUtils.SimpleStringSplitter(':')
            colonSplitter.setString(enabledServicesSetting)
            while (colonSplitter.hasNext()) {
                val componentName = colonSplitter.next()
                if (componentName.equals(expectedComponentName, ignoreCase = true)) {
                    return true
                }
            }
        }
        return false
    }

    private fun requestAllPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.SEND_SMS,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            permissions.add(Manifest.permission.FOREGROUND_SERVICE)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            permissions.add(Manifest.permission.FOREGROUND_SERVICE_LOCATION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.FOREGROUND_SERVICE_DATA_SYNC)
        }

        ActivityCompat.requestPermissions(
            this,
            permissions.toTypedArray(),
            permissionCode
        )
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == permissionCode) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                startService(Intent(this, ShakeDetectorService::class.java))
            } else {
                Toast.makeText(this, "Permissions are required for the app to function.", Toast.LENGTH_LONG).show()
            }
        }
    }
}
