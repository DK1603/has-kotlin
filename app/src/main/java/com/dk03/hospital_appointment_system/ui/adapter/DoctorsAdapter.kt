package com.dk03.hospital_appointment_system.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.dk03.hospital_appointment_system.R
import com.dk03.hospital_appointment_system.model.UserModelDoctor

class DoctorsAdapter(private var doctorList: List<UserModelDoctor>) :
    RecyclerView.Adapter<DoctorsAdapter.DoctorViewHolder>() {

    class DoctorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val doctorName: TextView = itemView.findViewById(R.id.textViewDoctorName)
        val doctorSpecialty: TextView = itemView.findViewById(R.id.textViewTypeName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DoctorViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_doctor, parent, false)
        return DoctorViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: DoctorViewHolder, position: Int) {
        val doctor = doctorList[position]
        holder.doctorName.text = "${doctor.name} ${doctor.surname}"
        holder.doctorSpecialty.text = doctor.doctorType
    }

    override fun getItemCount(): Int {
        return doctorList.size
    }

    fun updateList(newList: List<UserModelDoctor>) {
        doctorList = newList
        notifyDataSetChanged()
    }
}
