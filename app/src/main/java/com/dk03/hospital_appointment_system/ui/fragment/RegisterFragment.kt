package com.dk03.hospital_appointment_system.ui.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.viewModels
import androidx.lifecycle.observe
import androidx.navigation.fragment.findNavController
import com.dk03.hospital_appointment_system.R
import com.dk03.hospital_appointment_system.databinding.FragmentRegisterBinding
import com.dk03.hospital_appointment_system.ui.viewmodel.RegisterViewModel
import com.dk03.hospital_appointment_system.ui.viewmodel.UserModelState
import com.dk03.hospital_appointment_system.util.Constants
import com.dk03.hospital_appointment_system.util.showToast

class RegisterFragment : Fragment() {

    private lateinit var mbinding: FragmentRegisterBinding
    private val viewModel: RegisterViewModel by viewModels()
    private lateinit var mContext: FragmentActivity

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mContext = requireActivity()
        UserModelState.USERTYPE.value = Constants.USERTYPEPATIENT
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mbinding = FragmentRegisterBinding.bind(view)
        initializeSpinner()
        switchControl()

        mbinding.loginBtn.setOnClickListener {
            val directions = RegisterFragmentDirections.actionRegisterFragmentToLoginFragment()
            findNavController().navigate(directions)
        }

        mbinding.registerBtn.setOnClickListener {
            val name = mbinding.loginNameTextField.text?.toString()
            val surname = mbinding.loginSurNameTextField.text?.toString()
            val email = mbinding.loginEmailTextField.text?.toString()
            val password = mbinding.loginPasswordTextField.text?.toString()

            if (validateInput(name, surname, email, password)) {
                viewModel.mcontext = mContext
                viewModel.name = mbinding.loginNameTextField.text
                viewModel.surName = mbinding.loginSurNameTextField.text
                viewModel.email = mbinding.loginEmailTextField.text
                viewModel.password = mbinding.loginPasswordTextField.text

                viewModel.onRegisterClict()
                UserModelState.ISFAIL.observe(viewLifecycleOwner, { isfail ->
                    if (isfail == true) {
                        showToast(mContext, "Something went wrong")
                        UserModelState.ISFAIL.value = false
                    }
                })
                UserModelState.ISUSERCONNECTED.observe(viewLifecycleOwner, {
                    if (it == true) {
                        showToast(mContext, "Registration successful! Proceed to Log in stage.")
                        Handler(Looper.getMainLooper()).postDelayed({
                            showRegistrationSuccessDialog()
                        }, 1000) // 2 seconds delay
                    }
                })
            } else {
                showToast(mContext, "Please fill in all fields")
            }
        }
    }

    private fun validateInput(name: String?, surname: String?, email: String?, password: String?): Boolean {
        return !name.isNullOrEmpty() && !surname.isNullOrEmpty() && !email.isNullOrEmpty() && !password.isNullOrEmpty()
    }

    private fun showRegistrationSuccessDialog() {
        AlertDialog.Builder(mContext).apply {
            setTitle("Registration Successful")
            setMessage("Registration successful! Proceed to Log in stage.")
            setPositiveButton("OK") { _, _ ->
                val directions = RegisterFragmentDirections.actionRegisterFragmentToLoginFragment()
                findNavController().navigate(directions)
            }
            setCancelable(false)
            create()
            show()
        }
    }

    private fun switchControl() {
        mbinding.userTypeSwitch.setOnCheckedChangeListener { _, onswitch ->
            mbinding.loginNameTextField.text?.clear()
            mbinding.loginSurNameTextField.text?.clear()
            mbinding.loginEmailTextField.text?.clear()
            mbinding.loginPasswordTextField.text?.clear()

            if (onswitch) {
                UserModelState.USERTYPE.value = Constants.USERTYPEDOCTOR
                mbinding.userTypeTextView.text = "Doctor Register"
                mbinding.imageView.setImageResource(R.drawable.hospital_icon) // Change image to doctor icon
                mbinding.doctorLayout.visibility = View.VISIBLE
            } else {
                UserModelState.USERTYPE.value = Constants.USERTYPEPATIENT
                mbinding.userTypeTextView.text = "Patient Register"
                mbinding.imageView.setImageResource(R.drawable.patient_icon) // Change image to patient icon
                mbinding.doctorLayout.visibility = View.INVISIBLE
            }
        }
    }

    private fun initializeSpinner() {
        val options = arrayOf(
            Constants.DOCTORTYPE_radiology,
            Constants.DOCTORTYPE_cardiology,
            Constants.DOCTORTYPE_neurology,
            Constants.DOCTORTYPE_urology,
            Constants.DOCTORTYPE_pediatrics,
            Constants.DOCTORTYPE_dermatology,
        )
        val adapter = ArrayAdapter(mContext, android.R.layout.simple_spinner_dropdown_item, options)
        mbinding.spinnerDoctorType.adapter = adapter

        mbinding.spinnerDoctorType.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View, position: Int, id: Long) {
                UserModelState.DOCTORTYPE.value = options[position]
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
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_register, container, false)
    }

    companion object {

    }
}
