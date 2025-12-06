package com.example.saferoute


import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager


class LocationHelper(private val context: Context) {


    @SuppressLint("MissingPermission")
    fun getLocation(): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
    }
}