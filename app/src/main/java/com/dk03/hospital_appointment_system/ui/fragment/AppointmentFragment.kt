package com.dk03.hospital_appointment_system.ui.fragment

import android.app.AlertDialog
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.MutableLiveData
import androidx.navigation.fragment.findNavController
import com.dk03.hospital_appointment_system.R
import com.dk03.hospital_appointment_system.databinding.FragmentAppointmentBinding
import com.dk03.hospital_appointment_system.helper.FirabaseDBHelper
import com.dk03.hospital_appointment_system.helper.GmsAppointmetHelper
import com.dk03.hospital_appointment_system.model.AppointmentModel
import com.dk03.hospital_appointment_system.model.UserModelDoctor
import com.dk03.hospital_appointment_system.util.showLogDebug
import com.dk03.hospital_appointment_system.util.showToast
import com.google.android.material.card.MaterialCardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class AppointmentFragment : Fragment() {

    private lateinit var mContext: FragmentActivity
    private lateinit var mBinding: FragmentAppointmentBinding
    private var doctorList: ArrayList<UserModelDoctor> = ArrayList()
    private var doctorNameList: ArrayList<String> = ArrayList()
    private var selectedDRIndex: MutableLiveData<Int> = MutableLiveData()
    private val appointmentHelper = GmsAppointmetHelper()
    private var filteredDoctors: ArrayList<UserModelDoctor> = ArrayList()
    private var selectedSpecialtyCard: MaterialCardView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mContext = requireActivity()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mBinding = FragmentAppointmentBinding.bind(view)
        selectedDRIndex.value = 0

        FirabaseDBHelper.userDoctorRef().addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    doctorList.clear() // Clear the previous data to avoid duplicates
                    for (snap in snapshot.children) {
                        val doctorUser = snap.getValue(UserModelDoctor::class.java)
                        if (doctorUser != null) {
                            doctorList.add(doctorUser)
                        }
                    }
                    // Log the number of doctors fetched
                    showLogDebug(TAG, "Number of doctors fetched: ${doctorList.size}")
                    initializeSpinner() // Reinitialize spinner with the updated doctor list
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error
            }
        })

        val builder = AlertDialog.Builder(mContext)
        builder.setTitle("Confirm Appointment")

        mBinding.backBtn.setOnClickListener {
            findNavController().navigateUp()
        }

        mBinding.btn9.setOnClickListener { bookAppointment(builder, "09:00") }
        mBinding.btn10.setOnClickListener { bookAppointment(builder, "10:00") }
        mBinding.btn11.setOnClickListener { bookAppointment(builder, "11:00") }
        mBinding.btn12.setOnClickListener { bookAppointment(builder, "12:00") }
        mBinding.btn13.setOnClickListener { bookAppointment(builder, "13:00") }
        mBinding.btn14.setOnClickListener { bookAppointment(builder, "14:00") }
        mBinding.btn15.setOnClickListener { bookAppointment(builder, "15:00") }
        mBinding.btn16.setOnClickListener { bookAppointment(builder, "16:00") }

        setSpecialtyButtonListeners()
        setSpinnerBackground()
    }

    private fun bookAppointment(builder: AlertDialog.Builder, time: String) {
        // Check if the selected time slot is already booked
        val isBooked = when (time) {
            "09:00" -> mBinding.btn9.cardBackgroundColor?.defaultColor == ContextCompat.getColor(
                mContext,
                R.color.red
            )
            "10:00" -> mBinding.btn10.cardBackgroundColor?.defaultColor == ContextCompat.getColor(
                mContext,
                R.color.red
            )
            "11:00" -> mBinding.btn11.cardBackgroundColor?.defaultColor == ContextCompat.getColor(
                mContext,
                R.color.red
            )
            "12:00" -> mBinding.btn12.cardBackgroundColor?.defaultColor == ContextCompat.getColor(
                mContext,
                R.color.red
            )
            "13:00" -> mBinding.btn13.cardBackgroundColor?.defaultColor == ContextCompat.getColor(
                mContext,
                R.color.red
            )
            "14:00" -> mBinding.btn14.cardBackgroundColor?.defaultColor == ContextCompat.getColor(
                mContext,
                R.color.red
            )
            "15:00" -> mBinding.btn15.cardBackgroundColor?.defaultColor == ContextCompat.getColor(
                mContext,
                R.color.red
            )
            "16:00" -> mBinding.btn16.cardBackgroundColor?.defaultColor == ContextCompat.getColor(
                mContext,
                R.color.red
            )
            else -> false
        }

        if (isBooked) {
            // Show message if the selected time slot is already booked
            AlertDialog.Builder(mContext)
                .setMessage("It is already booked. Please choose another time.")
                .setPositiveButton(android.R.string.ok, null)
                .show()
            return
        }

        builder.setMessage("Would you like to book at $time?")
        builder.setPositiveButton(android.R.string.yes) { _, _ ->
            val selectedDoctor = filteredDoctors[selectedDRIndex.value!!]
            val appointmentModel = AppointmentModel(
                appointmentID = "",
                date = time,
                patientID = FirebaseAuth.getInstance().currentUser?.uid.toString(),
                doctorID = selectedDoctor.uid,
                doctorName = " Dr. ${selectedDoctor.name}",
                specialty = selectedDoctor.doctorType
            )
            appointmentHelper.createAppointment(appointmentModel) {
                if (it) {
                    setButtonColor(time, R.color.red)
                    // Show success dialog
                    AlertDialog.Builder(mContext)
                        .setMessage("Booking completed! Please go back to the main page.")
                        .setPositiveButton(android.R.string.ok) { _, _ ->
                            findNavController().navigateUp()
                        }
                        .setCancelable(false)
                        .show()
                }
            }
        }

        builder.setNegativeButton(android.R.string.no) { dialog, _ -> dialog.dismiss() }
        builder.show()
    }


    private fun setButtonColor(time: String, colorRes: Int) {
        val color = ContextCompat.getColor(mContext, colorRes)
        when (time) {
            "09:00" -> mBinding.btn9.setCardBackgroundColor(color)
            "10:00" -> mBinding.btn10.setCardBackgroundColor(color)
            "11:00" -> mBinding.btn11.setCardBackgroundColor(color)
            "12:00" -> mBinding.btn12.setCardBackgroundColor(color)
            "13:00" -> mBinding.btn13.setCardBackgroundColor(color)
            "14:00" -> mBinding.btn14.setCardBackgroundColor(color)
            "15:00" -> mBinding.btn15.setCardBackgroundColor(color)
            "16:00" -> mBinding.btn16.setCardBackgroundColor(color)
        }
    }

    private fun resetButtonColors() {
        val defaultColor = ContextCompat.getColor(mContext, R.color.signUpButtonColor)
        mBinding.btn9.setCardBackgroundColor(defaultColor)
        mBinding.btn10.setCardBackgroundColor(defaultColor)
        mBinding.btn11.setCardBackgroundColor(defaultColor)
        mBinding.btn12.setCardBackgroundColor(defaultColor)
        mBinding.btn13.setCardBackgroundColor(defaultColor)
        mBinding.btn14.setCardBackgroundColor(defaultColor)
        mBinding.btn15.setCardBackgroundColor(defaultColor)
        mBinding.btn16.setCardBackgroundColor(defaultColor)
    }

    private fun disableTimeButtons() {
        mBinding.btn9.isEnabled = false
        mBinding.btn10.isEnabled = false
        mBinding.btn11.isEnabled = false
        mBinding.btn12.isEnabled = false
        mBinding.btn13.isEnabled = false
        mBinding.btn14.isEnabled = false
        mBinding.btn15.isEnabled = false
        mBinding.btn16.isEnabled = false
    }

    private fun enableTimeButtons() {
        mBinding.btn9.isEnabled = true
        mBinding.btn10.isEnabled = true
        mBinding.btn11.isEnabled = true
        mBinding.btn12.isEnabled = true
        mBinding.btn13.isEnabled = true
        mBinding.btn14.isEnabled = true
        mBinding.btn15.isEnabled = true
        mBinding.btn16.isEnabled = true
    }

    private fun checkBookedSlots() {
        if (filteredDoctors.isEmpty() || selectedDRIndex.value == null || selectedDRIndex.value!! >= filteredDoctors.size) {
            // Log or handle the empty state appropriately
            showLogDebug(TAG, "No doctors available for the selected specialty.")
            showToast(mContext, "No doctors available for the selected specialty.")
            disableTimeButtons()
            return
        }

        resetButtonColors() // Reset button colors before checking booked slots
        val doctorID = filteredDoctors[selectedDRIndex.value!!].uid
        appointmentHelper.getAppointmentsForDoctor(doctorID) { appointments ->
            appointments.forEach { appointment ->
                setButtonColor(appointment.date ?: "", R.color.red)
            }
        }
    }

    private fun filterDoctorsBySpecialty(specialty: String) {
        filteredDoctors.clear()
        doctorNameList.clear()

        // Log the specialty being filtered
        showLogDebug(TAG, "Filtering doctors by specialty: $specialty")

        for (doctor in doctorList) {
            // Log each doctor's specialty
            showLogDebug(TAG, "Doctor: ${doctor.name} ${doctor.surname}, Specialty: ${doctor.doctorType}")

            if (doctor.doctorType == specialty) {
                filteredDoctors.add(doctor)
                doctor.name?.let { doctorNameList.add("  ${doctor.name} ${doctor.surname}") }
            }
        }
        initializeSpinner()
        if (filteredDoctors.isNotEmpty()) {
            checkBookedSlots()
            enableTimeButtons()
        } else {
            showToast(mContext, "No doctors available for the selected specialty.")
            disableTimeButtons()
        }
        // Log the filtered doctors
        showLogDebug(TAG, "Filtered doctors count: ${filteredDoctors.size}")
    }

    private fun setSpecialtyButtonListeners() {
        mBinding.radiologyCard.setOnClickListener { onSpecialtySelected(it as MaterialCardView, DOCTORTYPE_RADIOLOGY) }
        mBinding.cardiologyCard.setOnClickListener { onSpecialtySelected(it as MaterialCardView, DOCTORTYPE_CARDIOLOGY) }
        mBinding.neurologyCard.setOnClickListener { onSpecialtySelected(it as MaterialCardView, DOCTORTYPE_NEUROLOGY) }
        mBinding.urologyCard.setOnClickListener { onSpecialtySelected(it as MaterialCardView, DOCTORTYPE_UROLOGY) }
        mBinding.pediatricsCard.setOnClickListener { onSpecialtySelected(it as MaterialCardView, DOCTORTYPE_PEDIATRICS) }
        mBinding.dermatologyCard.setOnClickListener { onSpecialtySelected(it as MaterialCardView, DOCTORTYPE_DERMATOLOGY) }
    }

    private fun onSpecialtySelected(selectedCard: MaterialCardView, specialty: String) {
        selectedSpecialtyCard?.setCardBackgroundColor(ContextCompat.getColor(mContext, R.color.grey))
        selectedCard.setCardBackgroundColor(ContextCompat.getColor(mContext, R.color.signUpButtonColor))
        selectedSpecialtyCard = selectedCard
        resetButtonColors()
        filterDoctorsBySpecialty(specialty)
    }

    private fun setSpinnerBackground() {
        val drawable: Drawable = ContextCompat.getDrawable(mContext, R.drawable.spinner_border)!!
        mBinding.spinnerDoctorSelected.background = drawable
    }

    private fun initializeSpinner() {
        doctorNameList.clear()
        for (doctor in filteredDoctors) {
            doctorNameList.add("  ${doctor.name} ${doctor.surname}")
        }
        val adapter = ArrayAdapter(mContext, android.R.layout.simple_spinner_dropdown_item, doctorNameList)
        mBinding.spinnerDoctorSelected.adapter = adapter
        adapter.notifyDataSetChanged()

        mBinding.spinnerDoctorSelected.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedDRIndex.value = position
                showLogDebug(TAG, "chosen : ${doctorNameList[position]}")
                checkBookedSlots()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // write code to perform some action
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_appointment, container, false)
    }

    companion object {
        const val TAG = "appointment fragment"
        const val DOCTORTYPE_RADIOLOGY = "radiology"
        const val DOCTORTYPE_CARDIOLOGY = "cardiology"
        const val DOCTORTYPE_NEUROLOGY = "neurology"
        const val DOCTORTYPE_UROLOGY = "urology"
        const val DOCTORTYPE_PEDIATRICS = "pediatrics"
        const val DOCTORTYPE_DERMATOLOGY = "dermatology"
    }
}
