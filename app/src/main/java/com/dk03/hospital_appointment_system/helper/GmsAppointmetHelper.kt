package com.dk03.hospital_appointment_system.helper

import com.dk03.hospital_appointment_system.model.AppointmentModel
import com.dk03.hospital_appointment_system.util.FirabaseConstants
import com.dk03.hospital_appointment_system.util.showLogDebug
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class GmsAppointmetHelper {

    fun createAppointment(appointmentModel: AppointmentModel, callback: (Boolean) -> Unit) {
        appointmentModel.doctorID?.let {
            val db = FirabaseDBHelper.appointment().child(FirabaseConstants.doctor).child(it)
            val key = db.push().key.toString()
            db.child(key).setValue(appointmentModel).addOnCompleteListener { taskResult ->
                if (taskResult.isSuccessful) {
                    showLogDebug(TAG, "dr successful")
                    callback(true)
                } else {
                    callback(false)
                }
            }
        }

        appointmentModel.patientID?.let {
            val db = FirabaseDBHelper.appointment().child(FirabaseConstants.patient).child(it)
            val key = db.push().key.toString()
            db.child(key).setValue(appointmentModel).addOnCompleteListener { taskResult ->
                if (taskResult.isSuccessful) {
                    showLogDebug(TAG, "patient successful")
                }
            }
        }
    }

    fun getAppointmentsForDoctor(doctorID: String, callback: (List<AppointmentModel>) -> Unit) {
        FirabaseDBHelper.appointment().child(FirabaseConstants.doctor).child(doctorID)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val appointments = mutableListOf<AppointmentModel>()
                    snapshot.children.forEach {
                        val appointment = it.getValue(AppointmentModel::class.java)
                        appointment?.let { appointments.add(it) }
                    }
                    callback(appointments)
                }

                override fun onCancelled(error: DatabaseError) {
                    callback(emptyList())
                }
            })
    }

    companion object {
        const val TAG = "GMS APPOINTMENT"
    }
}


