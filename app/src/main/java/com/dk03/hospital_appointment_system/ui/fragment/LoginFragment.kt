package com.dk03.hospital_appointment_system.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.viewModels
import androidx.lifecycle.observe
import androidx.navigation.fragment.findNavController
import com.dk03.hospital_appointment_system.R
import com.dk03.hospital_appointment_system.databinding.FragmentLoginBinding
import com.dk03.hospital_appointment_system.helper.FirabaseDBHelper
import com.dk03.hospital_appointment_system.ui.viewmodel.LoginViewModel
import com.dk03.hospital_appointment_system.ui.viewmodel.UserModelState
import com.dk03.hospital_appointment_system.util.Constants
import com.dk03.hospital_appointment_system.util.showToast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener

class LoginFragment : Fragment() {

    private lateinit var mbinding: FragmentLoginBinding
    private lateinit var mContext: FragmentActivity
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UserModelState.USERTYPE.value = Constants.USERTYPEPATIENT
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mContext = requireActivity()
        mbinding = FragmentLoginBinding.bind(view)
        switchControl()

        mbinding.registerBtn.setOnClickListener {
            val direction = LoginFragmentDirections.actionLoginFragmentToRegisterFragment()
            findNavController().navigate(direction)
        }

        mbinding.loginBtn.setOnClickListener {
            val email = mbinding.loginEmailTextField.text?.toString()
            val password = mbinding.loginPasswordTextField.text?.toString()

            if (validateInput(email, password)) {
                viewModel.mcontext = mContext
                viewModel.email = mbinding.loginEmailTextField.text
                viewModel.password = mbinding.loginPasswordTextField.text

                viewModel.onLoginClicted()

                UserModelState.ISFAIL.observe(viewLifecycleOwner) { isFail ->
                    if (isFail == true) {
                        mbinding.loginEmailTextField.text?.clear()
                        mbinding.loginPasswordTextField.text?.clear()
                        showToast(mContext, "An error occurred")
                        UserModelState.ISFAIL.value = false
                    }
                }
                UserModelState.ISUSERCONNECTED.observe(viewLifecycleOwner) { isConnected ->
                    if (isConnected == true) {
                        navigateToHomePage()
                    }
                }
            } else {
                showToast(mContext, "Please enter valid email and password")
            }
        }
    }


    private fun validateInput(email: String?, password: String?): Boolean {
        return !email.isNullOrEmpty() && !password.isNullOrEmpty()
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    private fun switchControl() {
        mbinding.userTypeSwitchLogin.setOnCheckedChangeListener { _, isChecked ->
            // Reset all fields
            mbinding.loginEmailTextField.text?.clear()
            mbinding.loginPasswordTextField.text?.clear()

            if (isChecked) {
                UserModelState.USERTYPE.value = Constants.USERTYPEDOCTOR
                mbinding.userTypeTextViewLogin.text = "Doctor Login"
                mbinding.imageView.setImageResource(R.drawable.hospital_icon) // Change image to doctor icon
                mbinding.doctorIcon.setImageResource(R.drawable.patient_icon) // Change small icon to doctor icon
            } else {
                UserModelState.USERTYPE.value = Constants.USERTYPEPATIENT
                mbinding.userTypeTextViewLogin.text = "Patient Login"
                mbinding.imageView.setImageResource(R.drawable.patient_icon) // Change image to patient icon
                mbinding.doctorIcon.setImageResource(R.drawable.hospital_icon) // Change small icon to patient icon
            }
        }
    }

    private fun navigateToHomePage() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            FirabaseDBHelper.userPatientRef().child(currentUser.uid).addListenerForSingleValueEvent(object :
                ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        if (UserModelState.USERTYPE.value == Constants.USERTYPEPATIENT && findNavController().currentDestination?.id != R.id.homePagePationFragment) {
                            val directions = LoginFragmentDirections.actionLoginFragmentToHomePagePationFragment()
                            findNavController().navigate(directions)
                        }
                    } else {
                        FirabaseDBHelper.userDoctorRef().child(currentUser.uid).addListenerForSingleValueEvent(object : ValueEventListener {
                            override fun onDataChange(snapshot: DataSnapshot) {
                                if (snapshot.exists()) {
                                    if (UserModelState.USERTYPE.value == Constants.USERTYPEDOCTOR && findNavController().currentDestination?.id != R.id.homePageDoctorFragment) {
                                        val directions = LoginFragmentDirections.actionLoginFragmentToHomePageDoctorFragment()
                                        findNavController().navigate(directions)
                                    }
                                }
                            }

                            override fun onCancelled(error: DatabaseError) {
                                // Handle error
                            }
                        })
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    // Handle error
                }
            })
        }
    }


    companion object {
        const val TAG = "LOGIN_FRAGMENT"
    }
}
