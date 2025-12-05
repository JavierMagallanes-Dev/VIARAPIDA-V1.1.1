package com.viarapida.app.activities

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.viarapida.app.R
import com.viarapida.app.databinding.ActivityLoginBinding
import com.viarapida.app.utils.Validators

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var progressDialog: ProgressDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Configurar ProgressDialog
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage(getString(R.string.loading))
        progressDialog.setCancelable(false)

        setupListeners()

        Log.d("LoginActivity", "Firebase Auth inicializado correctamente")
    }

    private fun setupListeners() {
        // Botón de login
        binding.btnLogin.setOnClickListener {
            attemptLogin()
        }

        // Link de registro
        binding.tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun attemptLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        // Validaciones
        if (!validateInputs(email, password)) {
            return
        }

        // Realizar login con Firebase
        loginWithFirebase(email, password)
    }

    private fun validateInputs(email: String, password: String): Boolean {
        // Validar campos vacíos
        if (!Validators.isNotEmpty(email) || !Validators.isNotEmpty(password)) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show()
            return false
        }

        // Validar formato de email
        if (!Validators.isValidEmail(email)) {
            binding.etEmail.error = getString(R.string.error_invalid_email)
            return false
        }

        // Validar longitud de contraseña
        if (!Validators.isValidPassword(password)) {
            binding.etPassword.error = getString(R.string.error_short_password)
            return false
        }

        return true
    }

    private fun loginWithFirebase(email: String, password: String) {
        showLoading()

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                hideLoading()
                Log.d("LoginActivity", "Login exitoso: ${authResult.user?.uid}")
                Toast.makeText(this, R.string.auth_success, Toast.LENGTH_SHORT).show()

                // Navegar a HomeActivity
                val intent = Intent(this, HomeActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { exception ->
                hideLoading()
                Log.e("LoginActivity", "Error en login: ${exception.message}")

                val errorMessage = when {
                    exception.message?.contains("no user record") == true ->
                        "No existe una cuenta con este correo"
                    exception.message?.contains("password is invalid") == true ->
                        "Contraseña incorrecta"
                    exception.message?.contains("network error") == true ->
                        getString(R.string.error_network)
                    else -> "Error: ${exception.message}"
                }

                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
    }

    private fun showLoading() {
        progressDialog.show()
    }

    private fun hideLoading() {
        if (progressDialog.isShowing) {
            progressDialog.dismiss()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (progressDialog.isShowing) {
            progressDialog.dismiss()
        }
    }
}