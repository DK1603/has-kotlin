package com.dk03.hospital_appointment_system.ui.viewmodel

import androidx.lifecycle.MutableLiveData
import com.google.firebase.auth.FirebaseAuth

object UserModelState {

    fun getFirebaseUser() = FirebaseAuth.getInstance().currentUser

    var ISUSERCONNECTED: MutableLiveData<Boolean> = MutableLiveData()

    var USERTYPE: MutableLiveData<String> = MutableLiveData()

    var DOCTORTYPE: MutableLiveData<String> = MutableLiveData()

    var ISFAIL: MutableLiveData<Boolean> = MutableLiveData()



}