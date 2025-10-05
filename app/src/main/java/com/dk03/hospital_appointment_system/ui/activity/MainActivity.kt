package com.dk03.hospital_appointment_system.ui.activity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.dk03.hospital_appointment_system.databinding.ActivityMainBinding
import com.google.firebase.FirebaseApp



class MainActivity : AppCompatActivity() {
    private lateinit var mbinding: ActivityMainBinding



    override fun onCreate(savedInstanceState: Bundle?) {
        FirebaseApp.initializeApp(this)


        supportActionBar?.hide()
        super.onCreate(savedInstanceState)
        mbinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(mbinding.root)



    }



}