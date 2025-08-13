package com.example.finalapp2.ui.theme.location

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.android.gms.location.*

class LocationViewModel : ViewModel() {
    private val _location = MutableLiveData<String>()
    val location: LiveData<String> = _location

    private var fusedClient: FusedLocationProviderClient? = null
    private var locationCallback: LocationCallback? = null

    @SuppressLint("MissingPermission")
    fun startLocationUpdates(context: Context) {
        fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val req = LocationRequest.create().apply {
            interval = 10000
            fastestInterval = 5000
            priority = Priority.PRIORITY_HIGH_ACCURACY
        }

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(res: LocationResult) {
                res.lastLocation?.let {
                    _location.postValue("${it.latitude}, ${it.longitude}")
                }
            }
        }

        fusedClient?.requestLocationUpdates(req, locationCallback!!, null)
    }

    fun stopLocationUpdates() {
        locationCallback?.let {
            fusedClient?.removeLocationUpdates(it)
        }
    }
}
