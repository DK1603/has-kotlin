package com.dk03.hospital_appointment_system.ui.fragment

import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.dk03.hospital_appointment_system.R
import com.dk03.hospital_appointment_system.databinding.FragmentManageAppointmentsBinding
import com.dk03.hospital_appointment_system.helper.FirabaseDBHelper
import com.dk03.hospital_appointment_system.model.AppointmentModel
import com.dk03.hospital_appointment_system.ui.adapter.AppointmentAdapter
import com.dk03.hospital_appointment_system.util.FirabaseConstants
import com.dk03.hospital_appointment_system.util.showToast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class ManageAppointmentsFragment : Fragment() {

    private lateinit var mContext: FragmentActivity
    private lateinit var mBinding: FragmentManageAppointmentsBinding
    private var appointmentList: ArrayList<AppointmentModel> = ArrayList()
    private lateinit var appointmentAdapter: AppointmentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mContext = requireActivity()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mBinding = FragmentManageAppointmentsBinding.bind(view)

        mBinding.recyclerViewAppointments.layoutManager = LinearLayoutManager(mContext)
        mBinding.recyclerViewAppointments.setHasFixedSize(true)

        appointmentAdapter = AppointmentAdapter(appointmentList) { appointment, action ->
            when (action) {
                AppointmentAdapter.Action.MAKE_NEW -> {
                    val directions = ManageAppointmentsFragmentDirections.actionManageAppointmentsFragmentToAppointmentFragment()
                    findNavController().navigate(directions)
                }
                AppointmentAdapter.Action.CANCEL -> {
                    showCancellationConfirmationDialog(appointment)
                }
            }
        }
        mBinding.recyclerViewAppointments.adapter = appointmentAdapter

        fetchAppointments()

        mBinding.backBtn.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun fetchAppointments() {
        val id: String = FirebaseAuth.getInstance().currentUser?.uid.toString()
        FirabaseDBHelper.appointment().child(FirabaseConstants.patient).child(id)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        appointmentList.clear()
                        for (snap in snapshot.children) {
                            val appointmentModel = snap.getValue(AppointmentModel::class.java)
                            if (appointmentModel != null) {
                                appointmentList.add(appointmentModel)
                            }
                        }
                        appointmentAdapter.notifyDataSetChanged()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle error
                }
            })
    }

    private fun showCancellationConfirmationDialog(appointment: AppointmentModel) {
        AlertDialog.Builder(mContext).apply {
            setTitle("Cancel Appointment")
            setMessage("Are you sure you want to cancel this appointment?")
            setPositiveButton("Yes") { _, _ ->
                cancelAppointment(appointment)
            }
            setNegativeButton("No", null)
            create()
            show()
        }
    }

    private fun cancelAppointment(appointment: AppointmentModel) {
        val appointmentId = appointment.appointmentID
        val doctorId = appointment.doctorID

        if (appointmentId != null && doctorId != null) {
            val patientTask = FirabaseDBHelper.appointment().child(FirabaseConstants.patient)
                .child(FirebaseAuth.getInstance().currentUser?.uid.toString())
                .child(appointmentId).removeValue()

            val doctorTask = FirabaseDBHelper.appointment().child(FirabaseConstants.doctor)
                .child(doctorId)
                .child(appointmentId).removeValue()

            patientTask.addOnCompleteListener { patientTaskResult ->
                if (patientTaskResult.isSuccessful) {
                    doctorTask.addOnCompleteListener { doctorTaskResult ->
                        if (doctorTaskResult.isSuccessful) {
                            appointmentList.remove(appointment)
                            appointmentAdapter.notifyDataSetChanged()
                            showToast(mContext, "Appointment cancelled successfully")
                        } else {
                            showToast(mContext, "Failed to cancel the appointment for the doctor")
                            Log.e("ManageAppointmentsFragment", "Failed to remove appointment from doctor's node", doctorTaskResult.exception)
                        }
                    }
                } else {
                    showToast(mContext, "Failed to cancel the appointment for the patient")
                    Log.e("ManageAppointmentsFragment", "Failed to remove appointment from patient's node", patientTaskResult.exception)
                }
            }
        } else {
            showToast(mContext, "Invalid appointment ID or doctor ID.")
            Log.e("ManageAppointmentsFragment", "Invalid appointment ID or doctor ID.")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_manage_appointments, container, false)
    }
}
