package com.example.model

import kotlinx.serialization.Serializable

@Serializable
data class Doctors(
    var docid: String? = null,
    var uid: String? = null,
    var fee: String? =null,
    var clinicName: String? = null,
    var doctorName: String? = null,
    var latitude: String? = null,
    var longitude: String? = null,
    var address: String? = null,
    var contactNumber: String? = null,
    var contactMail: String? = null,
    var rating: String? = null,
    var reviews: List<String?>? = null,
    var imageUrl: String? = null,
    var distance: Int? = null,
    var distanceUnit: String? = null,
    var experience : String? = null
)
