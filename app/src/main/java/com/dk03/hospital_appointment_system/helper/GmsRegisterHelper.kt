package com.dk03.hospital_appointment_system.helper

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.dk03.hospital_appointment_system.model.UserModelDoctor
import com.dk03.hospital_appointment_system.model.UserModelPatient
import com.dk03.hospital_appointment_system.ui.viewmodel.UserModelState
import com.dk03.hospital_appointment_system.util.Constants
import com.dk03.hospital_appointment_system.util.showLogDebug
import com.dk03.hospital_appointment_system.util.showLogError
import com.dk03.hospital_appointment_system.util.showToast

class GmsRegisterHelper {

    fun register(
        name: String,
        surname: String,
        email: String,
        password: String,
        mcontext: Context
    ) {
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { authResult ->
                if (authResult.isSuccessful) {
                    showLogDebug(TAG, "register successful")

                    val uid = FirebaseAuth.getInstance().uid ?: ""

                    if (UserModelState.USERTYPE.value == Constants.USERTYPEPATIENT) {
                        val userModelPatient = UserModelPatient(
                            name = name,
                            surname = surname,
                            email = email,
                            uid = uid
                        )

                        // Save patient info to Firebase
                        FirebaseDatabase.getInstance().getReference("userPatient")
                            .child(uid)
                            .setValue(userModelPatient)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    showToast(mcontext, "Patient registered successfully")
                                } else {
                                    showToast(mcontext, "Failed to register patient")
                                }
                            }
                    } else {
                        val userModelDoctor = UserModelDoctor(
                            doctorType = UserModelState.DOCTORTYPE.value ?: "",
                            email = email,
                            name = name,
                            surname = surname,
                            uid = uid
                        )

                        // Save doctor info to Firebase
                        FirebaseDatabase.getInstance().getReference("userDoctor")
                            .child(uid)
                            .setValue(userModelDoctor)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    showToast(mcontext, "Doctor registered successfully")
                                } else {
                                    showToast(mcontext, "Failed to register doctor")
                                }
                            }
                    }

                } else {
                    showToast(mcontext, "Register failed: ${authResult.exception?.message}")
                    showLogError(TAG, "register failed: ${authResult.exception?.message}")
                }
            }
    }

    companion object {
        const val TAG = "REGISTER HELPER"
    }
}



