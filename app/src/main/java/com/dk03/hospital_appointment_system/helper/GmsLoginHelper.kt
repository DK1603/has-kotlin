package com.dk03.hospital_appointment_system.helper

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.dk03.hospital_appointment_system.ui.viewmodel.UserModelState
import com.dk03.hospital_appointment_system.ui.viewmodel.UserModelState.ISFAIL
import com.dk03.hospital_appointment_system.ui.viewmodel.UserModelState.ISUSERCONNECTED
import com.dk03.hospital_appointment_system.ui.viewmodel.UserModelState.USERTYPE
import com.dk03.hospital_appointment_system.util.Constants
import com.dk03.hospital_appointment_system.util.showLogDebug
import com.dk03.hospital_appointment_system.util.showLogError
import com.dk03.hospital_appointment_system.util.showToast

class GmsLoginHelper {

    fun login(email: String, password: String, mcontext: Context) {
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { authResult ->
                if (authResult.isSuccessful) {
                    // Get user ID
                    val tempUID = authResult.result?.user?.uid.toString()
                    if (tempUID.isNotEmpty()) {
                        findUser(tempUID, mcontext)
                    } else {
                        ISUSERCONNECTED.value = false
                        ISFAIL.value = true
                        showToast(mcontext, "Login failed: User ID is null")
                        showLogError(TAG, "Login failed: User ID is null")
                    }
                } else {
                    ISUSERCONNECTED.value = false
                    ISFAIL.value = true
                    val error = authResult.exception?.message.toString()
                    showToast(mcontext, "LOGIN FAILED, {${error}}")
                    showLogError(TAG, "Login failed: ${error}")
                }
            }.addOnFailureListener { exception ->
                ISUSERCONNECTED.value = false
                ISFAIL.value = true
                val error = exception.message.toString()
                showToast(mcontext, "LOGIN FAILED, {${error}}")
                showLogError(TAG, "Login failed: ${error}")
            }
    }

    private fun findUser(uid: String, context: Context) {
        when (UserModelState.USERTYPE.value) {
            Constants.USERTYPEDOCTOR -> {
                FirabaseDBHelper.userDoctorRef().child(uid).get().addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val doc = task.result
                        if (doc?.exists() == true) {
                            ISUSERCONNECTED.value = true
                            USERTYPE.value = Constants.USERTYPEDOCTOR
                            ISFAIL.value = false
                            showLogDebug(TAG, "doctor login successful")
                        } else {
                            ISUSERCONNECTED.value = false
                            ISFAIL.value = true
                            showLogDebug(TAG, "Doctor not found")
                            showToast(context, "Doctor not found")
                        }
                    } else {
                        ISUSERCONNECTED.value = false
                        ISFAIL.value = true
                        val error = task.exception?.message.toString()
                        showLogDebug(TAG, "Doctor fetch failed: ${error}")
                        showToast(context, "Doctor fetch failed: ${error}")
                    }
                }.addOnFailureListener { exception ->
                    ISUSERCONNECTED.value = false
                    ISFAIL.value = true
                    val error = exception.message.toString()
                    showLogDebug(TAG, "Doctor fetch failed: ${error}")
                    showToast(context, "Doctor fetch failed: ${error}")
                }
            }
            Constants.USERTYPEPATIENT -> {
                FirabaseDBHelper.userPatientRef().child(uid).get().addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val patient = task.result
                        if (patient?.exists() == true) {
                            ISUSERCONNECTED.value = true
                            USERTYPE.value = Constants.USERTYPEPATIENT
                            ISFAIL.value = false
                            showLogDebug(TAG, "patient login successful")
                        } else {
                            ISUSERCONNECTED.value = false
                            ISFAIL.value = true
                            showLogDebug(TAG, "Patient not found")
                            showToast(context, "Patient not found")
                        }
                    } else {
                        ISUSERCONNECTED.value = false
                        ISFAIL.value = true
                        val error = task.exception?.message.toString()
                        showLogDebug(TAG, "Patient fetch failed: ${error}")
                        showToast(context, "Patient fetch failed: ${error}")
                    }
                }.addOnFailureListener { exception ->
                    ISUSERCONNECTED.value = false
                    ISFAIL.value = true
                    val error = exception.message.toString()
                    showLogDebug(TAG, "Patient fetch failed: ${error}")
                    showToast(context, "Patient fetch failed: ${error}")
                }
            }
            else -> {
                ISUSERCONNECTED.value = false
                ISFAIL.value = true
                showLogDebug(TAG, "Unknown user type")
                showToast(context, "Unknown user type")
            }
        }
    }

    companion object {
        const val TAG = "GMS LOGIN HELPER"
    }
}

