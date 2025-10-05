package com.dk03.hospital_appointment_system.model

data class UserModelDoctor(
    val doctorType: String = "",
    val email: String = "",
    val name: String = "",
    val surname: String = "",
    val uid: String = "",
    val specialty: String= "",
    val appointmentsToday: Int = 0


)


