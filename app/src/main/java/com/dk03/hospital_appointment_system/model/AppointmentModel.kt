package com.dk03.hospital_appointment_system.model

data class AppointmentModel(
    val appointmentID:String?=null,
    val doctorName: String = "",
    val specialty: String = "",
    val date:String?=null,
    val patientID:String?=null,
    val doctorID:String?=null
)
