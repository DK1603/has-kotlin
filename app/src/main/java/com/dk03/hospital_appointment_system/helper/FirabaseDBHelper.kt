package com.dk03.hospital_appointment_system.helper

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.dk03.hospital_appointment_system.util.FirabaseConstants

object FirabaseDBHelper {

    // Add the database URL constant
    private const val DATABASE_URL = "https://pinterestclone-d6454-default-rtdb.firebaseio.com/"

    // Update the FirebaseDatabase instance to use the custom database URL
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance(DATABASE_URL)

    fun rootRef(): DatabaseReference {
        return database.reference
    }

    fun userPatientRef(): DatabaseReference {
        return rootRef().child(FirabaseConstants.userPatientRef)
    }

    fun userDoctorRef(): DatabaseReference {
        return rootRef().child(FirabaseConstants.userDoctorRef)
    }

    fun appointment(): DatabaseReference {
        return rootRef().child(FirabaseConstants.appointment)
    }
}









/*
fun setFirebaseRecycler(recyclerView: RecyclerView) {
    val options = FirebaseRecyclerOptions.Builder<UserModelDoctor>()
        .setQuery(userDoctorRef(), UserModelDoctor::class.java).build()
    val adapterFire =
        object : FirebaseRecyclerAdapter<UserModelDoctor, FirabaseDoctorViewHolder>(options) {
            override fun onCreateViewHolder(
                parent: ViewGroup,
                viewType: Int
            ): FirabaseDoctorViewHolder {
                //Inflater
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_doctor, parent, false)
                return FirabaseDoctorViewHolder(view)
            }

            override fun onBindViewHolder(
                holderPopularity: FirabaseDoctorViewHolder,
                position: Int,
                model: UserModelDoctor
            ) {
                // Click item id
                val lisResUID = getRef(position).key
                holderPopularity.bindUI(model)
            }
        }
    adapterFire.startListening()
    recyclerView.adapter = adapterFire
}

 */



