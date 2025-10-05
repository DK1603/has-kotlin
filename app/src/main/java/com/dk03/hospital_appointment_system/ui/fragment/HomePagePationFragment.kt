package com.dk03.hospital_appointment_system.ui.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.GravityCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.dk03.hospital_appointment_system.R
import com.dk03.hospital_appointment_system.databinding.FragmentHomePagePationBinding
import com.dk03.hospital_appointment_system.helper.FirabaseDBHelper
import com.dk03.hospital_appointment_system.model.AppointmentModel
import com.dk03.hospital_appointment_system.model.UserModelDoctor
import com.dk03.hospital_appointment_system.model.UserModelPatient
import com.dk03.hospital_appointment_system.ui.adapter.AppointmentAdapter
import com.dk03.hospital_appointment_system.ui.adapter.DoctorsAdapter
import com.dk03.hospital_appointment_system.util.FirabaseConstants
import com.dk03.hospital_appointment_system.util.showToast
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class HomePagePationFragment : Fragment(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var mContext: FragmentActivity
    private lateinit var mBinding: FragmentHomePagePationBinding
    private var doctorList: ArrayList<UserModelDoctor> = ArrayList()
    private var appointmentList: ArrayList<AppointmentModel> = ArrayList()
    private lateinit var doctorsAdapter: DoctorsAdapter
    private lateinit var appointmentAdapter: AppointmentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mContext = requireActivity()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mBinding = FragmentHomePagePationBinding.bind(view)

        fetchAndSetPatientName()

        mBinding.addRandevu.setOnClickListener {
            val directions = HomePagePationFragmentDirections.actionHomePagePationFragmentToAppointmentFragment()
            findNavController().navigate(directions)
        }

        mBinding.rcyclerViewDoctors.layoutManager = LinearLayoutManager(mContext)
        mBinding.rcyclerViewDoctors.setHasFixedSize(true)
        doctorsAdapter = DoctorsAdapter(doctorList)
        mBinding.rcyclerViewDoctors.adapter = doctorsAdapter

        mBinding.rcyclerViewRandevu.layoutManager = LinearLayoutManager(mContext, LinearLayoutManager.HORIZONTAL, false)

        appointmentAdapter = AppointmentAdapter(appointmentList) { appointment, action ->
            when (action) {
                AppointmentAdapter.Action.MAKE_NEW -> {
                    findNavController().navigate(R.id.action_homePagePationFragment_to_appointmentFragment)
                }
                AppointmentAdapter.Action.CANCEL -> {
                    cancelAppointment(appointment)
                }
            }
        }
        mBinding.rcyclerViewRandevu.adapter = appointmentAdapter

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
                    Log.e("HomePagePationFragment", "Failed to fetch appointments", error.toException())
                }
            })

        FirabaseDBHelper.userDoctorRef().addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    doctorList.clear()
                    for (snap in snapshot.children) {
                        val doctorUser = snap.getValue(UserModelDoctor::class.java)
                        if (doctorUser != null) {
                            doctorList.add(doctorUser)
                        }
                    }
                    doctorsAdapter.notifyDataSetChanged()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("HomePagePationFragment", "Failed to fetch doctors", error.toException())
            }
        })

        mBinding.menuBtn.setOnClickListener {
            mBinding.drawerLayout.openDrawer(GravityCompat.START)
        }

        mBinding.navView.setNavigationItemSelectedListener(this)

        mBinding.searchBtn.setOnClickListener {
            val searchText = mBinding.searchEditText.text.toString().trim()
            searchDoctors(searchText)
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_contacts -> {
                findNavController().navigate(R.id.action_homePagePationFragment_to_contactsFragment)
            }
            R.id.nav_appointments -> {
                findNavController().navigate(R.id.action_homePagePationFragment_to_manageAppointmentsFragment)
            }
            R.id.nav_logout -> {
                FirebaseAuth.getInstance().signOut()
                findNavController().navigate(R.id.action_homePagePationFragment_to_loginFragment)
            }
        }
        mBinding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun searchDoctors(query: String) {
        val filteredList = doctorList.filter {
            it.name.contains(query, true) || it.surname.contains(query, true) || it.doctorType.contains(query, true)
        }
        doctorsAdapter.updateList(filteredList)
    }

    private fun cancelAppointment(appointment: AppointmentModel) {
        val appointmentId = appointment.appointmentID
        if (appointmentId != null) {
            FirabaseDBHelper.appointment().child(FirabaseConstants.patient)
                .child(FirebaseAuth.getInstance().currentUser?.uid.toString())
                .child(appointmentId).removeValue().addOnSuccessListener {
                    appointmentList.remove(appointment)
                    appointmentAdapter.notifyDataSetChanged()
                }.addOnFailureListener {
                    // Handle the error, e.g., show a toast message
                    showToast(mContext, "Failed to cancel the appointment.")
                }
        } else {
            // Handle the null case, e.g., show a toast message
            showToast(mContext, "Invalid appointment ID.")
        }
    }


    override fun onResume() {
        super.onResume()
        fetchAndSetPatientName()
    }

    private fun fetchAndSetPatientName() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid.toString()
        FirabaseDBHelper.userPatientRef().child(userId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val patient = snapshot.getValue(UserModelPatient::class.java)
                    if (patient != null) {
                        mBinding.patientNameTextView.text = "${patient.name} ${patient.surname}"
                        Log.d("HomePagePationFragment", "Patient name: ${patient.name}")
                    } else {
                        Log.d("HomePagePationFragment", "Patient data is null")
                    }
                } else {
                    Log.d("HomePagePationFragment", "Snapshot does not exist")
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("HomePagePationFragment", "Failed to fetch patient data", error.toException())
            }
        })
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home_page_pation, container, false)
    }

    companion object {
        const val TAG = "HomePagePationFragment"
    }
}
