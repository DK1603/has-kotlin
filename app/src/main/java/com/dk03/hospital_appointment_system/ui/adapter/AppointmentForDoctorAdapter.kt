package com.dk03.hospital_appointment_system.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.dk03.hospital_appointment_system.R
import com.dk03.hospital_appointment_system.helper.FirabaseDBHelper
import com.dk03.hospital_appointment_system.model.AppointmentModel
import com.dk03.hospital_appointment_system.model.UserModelPatient
import com.dk03.hospital_appointment_system.util.showLogError
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class AppointmentForDoctorAdapter(private val appintmentList: ArrayList<AppointmentModel>) :
    RecyclerView.Adapter<AppointmentForDoctorAdapter.MyViewHolder>() {

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val pationName: TextView = itemView.findViewById(R.id.pationName)
        val pationDate: TextView = itemView.findViewById(R.id.pationDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.appointmrent_for_doctor_item, parent, false)
        return MyViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val currentItem = appintmentList[position]

        holder.pationDate.text = currentItem.date

        // Fetch patient's name using patientID
        FirabaseDBHelper.userPatientRef().child(currentItem.patientID!!).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val patient = snapshot.getValue(UserModelPatient::class.java)
                patient?.let {
                    holder.pationName.text = "${it.name} ${it.surname}"
                } ?: run {
                    holder.pationName.text = "Unknown"
                }
            }

            override fun onCancelled(error: DatabaseError) {
                showLogError("AppointmentForDoctorAdapter", "Failed to fetch patient details: ${error.message}")
                holder.pationName.text = "Unknown"
            }
        })
    }

    override fun getItemCount(): Int {
        return appintmentList.size
    }
}
