package com.dk03.hospital_appointment_system.ui.viewmodel

import android.content.Context
import android.text.Editable
import androidx.lifecycle.ViewModel
import com.dk03.hospital_appointment_system.helper.GmsLoginHelper
import com.dk03.hospital_appointment_system.util.showToast

class LoginViewModel : ViewModel() {

    var email: Editable? = null
    var password: Editable? = null

    var mcontext: Context? = null

    fun formValidate(): Boolean {
        if (email.isNullOrEmpty() || password.isNullOrEmpty()) {
            mcontext?.let { showToast(it, "All fields are required") }
            return false
        }
        return true
    }

    fun onLoginClicted() {
        if (!formValidate()) {
            return
        } else {
            mcontext?.let { GmsLoginHelper().login(email.toString(), password.toString(), it) }
        }
    }

    companion object {
        const val TAG = "LOGIN_VIEWMODEL"
    }
}
