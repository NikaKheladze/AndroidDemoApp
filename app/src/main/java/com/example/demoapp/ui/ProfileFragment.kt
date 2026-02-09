package com.example.demoapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.demoapp.R
import com.example.demoapp.auth.FirebaseAuthHelper
import com.example.demoapp.databinding.FragmentProfileBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseUser

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        updateUI()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }

    private fun updateUI() {
        val user = FirebaseAuthHelper.getCurrentUser()
        if (user != null) {
            showUserInfo(user)
        } else {
            showNotSignedIn()
        }
    }

    private fun showUserInfo(user: FirebaseUser) {
        binding.cardUserInfo.visibility = View.VISIBLE
        binding.btnSignIn.visibility = View.GONE
        binding.btnSignOut.visibility = View.VISIBLE
        binding.tvNotSignedIn.visibility = View.GONE

        binding.tvEmail.text = user.email ?: "N/A"
        binding.tvUid.text = user.uid
    }

    private fun showNotSignedIn() {
        binding.cardUserInfo.visibility = View.GONE
        binding.btnSignIn.visibility = View.VISIBLE
        binding.btnSignOut.visibility = View.GONE
        binding.tvNotSignedIn.visibility = View.VISIBLE
    }

    private fun setupListeners() {
        binding.btnSignIn.setOnClickListener {
            showSignInDialog()
        }

        binding.btnSignOut.setOnClickListener {
            FirebaseAuthHelper.signOut()
            Toast.makeText(requireContext(), "Signed out", Toast.LENGTH_SHORT).show()
            updateUI()
        }
    }

    private fun showSignInDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_sign_in, null)
        val emailEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etEmail)
        val passwordEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etPassword)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Sign In")
            .setView(dialogView)
            .setPositiveButton("Sign In", null)
            .setNeutralButton("Create Account", null)
            .setNegativeButton(R.string.cancel, null)
            .create()

        dialog.setOnShowListener {
            val signInButton = dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)
            val createAccountButton = dialog.getButton(android.app.AlertDialog.BUTTON_NEUTRAL)

            signInButton.setOnClickListener {
                val email = emailEditText.text?.toString()?.trim() ?: ""
                val password = passwordEditText.text?.toString() ?: ""

                if (email.isNotEmpty() && password.isNotEmpty()) {
                    FirebaseAuthHelper.signInWithEmailPassword(
                        email,
                        password,
                        onSuccess = { user ->
                            dialog.dismiss()
                            Toast.makeText(
                                requireContext(),
                                "Signed in as ${user.email}",
                                Toast.LENGTH_SHORT
                            ).show()
                            updateUI()
                        },
                        onFailure = { error ->
                            Toast.makeText(
                                requireContext(),
                                "Sign in failed: ${error.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                } else {
                    Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            }

            createAccountButton.setOnClickListener {
                val email = emailEditText.text?.toString()?.trim() ?: ""
                val password = passwordEditText.text?.toString() ?: ""

                if (email.isNotEmpty() && password.isNotEmpty()) {
                    if (password.length < 6) {
                        Toast.makeText(
                            requireContext(),
                            "Password must be at least 6 characters",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }

                    FirebaseAuthHelper.createUserWithEmailPassword(
                        email,
                        password,
                        onSuccess = { user ->
                            dialog.dismiss()
                            Toast.makeText(
                                requireContext(),
                                "Account created for ${user.email}",
                                Toast.LENGTH_SHORT
                            ).show()
                            updateUI()
                        },
                        onFailure = { error ->
                            Toast.makeText(
                                requireContext(),
                                "Account creation failed: ${error.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                } else {
                    Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
