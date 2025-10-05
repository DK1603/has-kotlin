package com.dk03.hospital_appointment_system.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.dk03.hospital_appointment_system.R
import com.dk03.hospital_appointment_system.databinding.FragmentHomePageDoctorBinding
import com.dk03.hospital_appointment_system.helper.FirabaseDBHelper
import com.dk03.hospital_appointment_system.helper.GmsAppointmetHelper
import com.dk03.hospital_appointment_system.model.AppointmentModel
import com.dk03.hospital_appointment_system.model.UserModelDoctor
import com.dk03.hospital_appointment_system.ui.adapter.AppointmentForDoctorAdapter
import com.dk03.hospital_appointment_system.util.FirabaseConstants

class HomePageDoctorFragment : Fragment(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var mContext: FragmentActivity
    private lateinit var mBinding: FragmentHomePageDoctorBinding
    private val appointmentHelper = GmsAppointmetHelper()
    private val appointmentList: ArrayList<AppointmentModel> = ArrayList()
    private lateinit var drawerLayout: DrawerLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mContext = requireActivity()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mBinding = FragmentHomePageDoctorBinding.bind(view)

        drawerLayout = mBinding.drawerLayout

        val toggle = ActionBarDrawerToggle(
            mContext,
            drawerLayout,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        mBinding.navView.setNavigationItemSelectedListener(this)

        mBinding.recycerViewforDoctor.layoutManager = LinearLayoutManager(mContext)

        mBinding.menuBtn.setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        fetchAndSetDoctorName()

        FirebaseAuth.getInstance().currentUser?.let { currentUser ->
            appointmentHelper.getAppointmentsForDoctor(currentUser.uid) { appointments ->
                appointmentList.clear()
                appointmentList.addAll(appointments)
                if (appointmentList.isEmpty()) {
                    mBinding.noAppointmentsTextView.visibility = View.VISIBLE
                } else {
                    mBinding.noAppointmentsTextView.visibility = View.GONE
                }
                mBinding.recycerViewforDoctor.adapter = AppointmentForDoctorAdapter(appointmentList)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        fetchAndSetDoctorName()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home_page_doctor, container, false)
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_about_me -> {
                findNavController().navigate(R.id.action_homePageDoctorFragment_to_aboutMeFragment)
            }
            R.id.nav_logout -> {
                FirebaseAuth.getInstance().signOut()
                findNavController().navigate(R.id.action_homePageDoctorFragment_to_loginFragment)
            }
        }
        drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun fetchAndSetDoctorName() {
        FirebaseAuth.getInstance().currentUser?.let { currentUser ->
            FirabaseDBHelper.userDoctorRef().child(currentUser.uid).addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val doctor = snapshot.getValue(UserModelDoctor::class.java)
                    doctor?.let {
                        mBinding.doctorNameTextView.text = "   ${it.name} ${it.surname}"
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle error
                }
            })
        }
    }
}

