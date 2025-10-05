package com.dk03.hospital_appointment_system.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.navigation.fragment.findNavController
import com.dk03.hospital_appointment_system.R
import com.dk03.hospital_appointment_system.databinding.FragmentAboutMeBinding
import com.dk03.hospital_appointment_system.model.UserModelDoctor
import com.dk03.hospital_appointment_system.helper.FirabaseDBHelper
import com.dk03.hospital_appointment_system.util.FirabaseConstants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class AboutMeFragment : Fragment() {

    private lateinit var mContext: FragmentActivity
    private lateinit var mBinding: FragmentAboutMeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mContext = requireActivity()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mBinding = FragmentAboutMeBinding.bind(view)

        mBinding.goBackBtn.setOnClickListener {
            findNavController().navigateUp()
        }

        FirebaseAuth.getInstance().currentUser?.let { currentUser ->
            FirabaseDBHelper.userDoctorRef().child(currentUser.uid).addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val doctor = snapshot.getValue(UserModelDoctor::class.java)
                    doctor?.let {
                        mBinding.helloDoctorTextView.text = "Dr. ${it.name} ${it.surname}"
                        mBinding.emailTextView.text = "${it.email}"
                        mBinding.doctorSpecialtyTextView.text = "Specialty: ${it.doctorType}"
                        getNumberOfAppointmentsForToday(currentUser.uid)
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle error
                }
            })
        }
    }

    private fun getNumberOfAppointmentsForToday(doctorId: String) {
        FirabaseDBHelper.appointment().child(FirabaseConstants.doctor).child(doctorId)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val count = snapshot.childrenCount
                    mBinding.numberOfAppointmentsTextView.text = "Number of Appointments Today: $count"
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle error
                }
            })
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_about_me, container, false)
    }

    companion object {
        const val TAG = "AboutMeFragment"
    }
}
