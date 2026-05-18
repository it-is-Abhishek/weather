package com.weathersnap.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class City(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) : Parcelable {
    val displayName: String = "$name, $country"
}
