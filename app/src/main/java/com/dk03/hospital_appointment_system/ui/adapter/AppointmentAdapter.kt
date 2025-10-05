package com.dk03.hospital_appointment_system.ui.adapter

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.dk03.hospital_appointment_system.R
import com.dk03.hospital_appointment_system.model.AppointmentModel

class AppointmentAdapter(
    private val appointmentList: ArrayList<AppointmentModel>,
    private val itemClickListener: (AppointmentModel, Action) -> Unit
) : RecyclerView.Adapter<AppointmentAdapter.MyViewHolder>() {

    enum class Action {
        MAKE_NEW, CANCEL
    }

    inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewDoctorName: TextView = itemView.findViewById(R.id.textViewDoctorName)
        val textViewSpecialty: TextView = itemView.findViewById(R.id.textViewSpecialty)
        val textViewDate: TextView = itemView.findViewById(R.id.textViewDate)

        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    val appointment = appointmentList[position]
                    showAppointmentOptionsDialog(appointment)
                }
            }
        }

        private fun showAppointmentOptionsDialog(appointment: AppointmentModel) {
            AlertDialog.Builder(itemView.context).apply {
                setTitle("Appointment Options")
                setMessage("Choose an option:")
                setPositiveButton("Make a new appointment") { _, _ ->
                    itemClickListener(appointment, Action.MAKE_NEW)
                }
                setNegativeButton("Cancel this appointment") { _, _ ->
                    itemClickListener(appointment, Action.CANCEL)
                }
                setNeutralButton("Close", null)
                create()
                show()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.appointment_item, parent, false)
        return MyViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val currentItem = appointmentList[position]
        holder.textViewDoctorName.text = currentItem.doctorName
        holder.textViewSpecialty.text = currentItem.specialty
        holder.textViewDate.text = currentItem.date
    }

    override fun getItemCount(): Int {
        return appointmentList.size
    }
}
