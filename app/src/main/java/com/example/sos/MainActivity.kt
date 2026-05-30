package com.example.sos

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var locationText: TextView
    private lateinit var sosButton: Button

    private val requiredPermissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.SEND_SMS,
        Manifest.permission.CALL_PHONE
    )

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val allGranted = permissions.all { it.value }
            if (allGranted) {
                startSOSProcess()
            } else {
                Toast.makeText(this, "All permissions are required to send SOS", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sosButton = findViewById(R.id.SOSButton)
        locationText = findViewById(R.id.locationText)

        val manageBtn = findViewById<Button>(R.id.manageContacts)
        manageBtn.setOnClickListener {
            startActivity(Intent(this, ContactManagementActivity::class.java))
        }

        sosButton.setOnClickListener {
            if (areAllPermissionsGranted()) {
                startSOSProcess()
            } else {
                permissionLauncher.launch(requiredPermissions)
            }
        }
    }

    private fun areAllPermissionsGranted(): Boolean {
        return requiredPermissions.all {
            ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun startSOSProcess() {
        LocationHelper.getLocation(this) { location ->

            val mapsUrl = "https://maps.google.com/?q=${location.latitude},${location.longitude}"
            locationText.text = mapsUrl

            val contacts = ContactStorage.getContacts(this)
            if (contacts.isEmpty()) {
                Toast.makeText(this, "No emergency contacts set", Toast.LENGTH_SHORT).show()
                return@getLocation
            }

            SmsHelper.sendSms(this, contacts, "EMERGENCY! I'm here: $mapsUrl")
            CallHelper.callNumber(this, contacts.first().number)
        }
    }
}
