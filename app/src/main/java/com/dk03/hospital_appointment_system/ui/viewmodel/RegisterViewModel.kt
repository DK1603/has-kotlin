package com.dk03.hospital_appointment_system.ui.viewmodel

import android.content.Context
import android.text.Editable
import androidx.lifecycle.*
import com.dk03.hospital_appointment_system.helper.GmsRegisterHelper

import com.dk03.hospital_appointment_system.util.showToast

class RegisterViewModel : ViewModel(){

    var name: Editable? = null
    var surName: Editable? = null
    var email: Editable? = null
    var password: Editable? = null

    var mcontext: Context? = null




    var result: MutableLiveData<Boolean> = MutableLiveData()

    private fun formValidate(): Boolean {
        if (name.toString().isEmpty() || name == null || surName.toString()
                .isEmpty() || surName == null || email.toString()
                .isEmpty() || email == null || password.toString().isEmpty() || password == null
        ) {
            mcontext?.let { showToast(it, "not all fields are filled") }
            return false
        }
        return true
    }


    fun onRegisterClict() {
        if (!formValidate()) {
            return
        } else {
            mcontext?.let {
                GmsRegisterHelper().register(
                    name.toString(),
                    surName.toString(),
                    email.toString(),
                    password.toString(),
                    it
                )
            }
        }
    }

    companion object {
        const val TAG = "REGSTER VIEWMODEL"
    }



}