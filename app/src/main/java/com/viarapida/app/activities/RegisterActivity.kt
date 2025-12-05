package com.viarapida.app.activities

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.viarapida.app.R
import com.viarapida.app.databinding.ActivityRegisterBinding
import com.viarapida.app.utils.Validators

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var progressDialog: ProgressDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar Firebase
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Configurar ProgressDialog
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage(getString(R.string.loading))
        progressDialog.setCancelable(false)

        setupListeners()

        Log.d("RegisterActivity", "Firebase Auth y Firestore inicializados")
    }

    private fun setupListeners() {
        // Botón de registro
        binding.btnRegister.setOnClickListener {
            attemptRegister()
        }

        // Link de login
        binding.tvLoginLink.setOnClickListener {
            finish() // Volver a LoginActivity
        }
    }

    private fun attemptRegister() {
        val name = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        // Validaciones
        if (!validateInputs(name, email, password)) {
            return
        }

        // Crear cuenta en Firebase
        registerWithFirebase(name, email, password)
    }

    private fun validateInputs(name: String, email: String, password: String): Boolean {
        // Validar campos vacíos
        if (!Validators.isNotEmpty(name) || !Validators.isNotEmpty(email) ||
            !Validators.isNotEmpty(password)) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show()
            return false
        }

        // Validar nombre
        if (!Validators.isValidName(name)) {
            binding.etFullName.error = "El nombre debe tener al menos 3 caracteres"
            return false
        }

        // Validar email
        if (!Validators.isValidEmail(email)) {
            binding.etEmail.error = getString(R.string.error_invalid_email)
            return false
        }

        // Validar contraseña
        if (!Validators.isValidPassword(password)) {
            binding.etPassword.error = getString(R.string.error_short_password)
            return false
        }

        return true
    }

    private fun registerWithFirebase(name: String, email: String, password: String) {
        showLoading()

        // Crear usuario en Firebase Authentication
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                val userId = authResult.user?.uid ?: ""
                Log.d("RegisterActivity", "Usuario creado en Auth: $userId")

                // Crear documento en Firestore
                createUserDocument(userId, name, email)
            }
            .addOnFailureListener { exception ->
                hideLoading()
                Log.e("RegisterActivity", "Error en registro: ${exception.message}")

                val errorMessage = when {
                    exception.message?.contains("email address is already in use") == true ->
                        "Este correo ya está registrado"
                    exception.message?.contains("network error") == true ->
                        getString(R.string.error_network)
                    else -> "Error: ${exception.message}"
                }

                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
    }

    private fun createUserDocument(userId: String, name: String, email: String) {
        val user = hashMapOf(
            "name" to name,
            "email" to email,
            "isAdmin" to false,
            "createdAt" to FieldValue.serverTimestamp()
        )

        db.collection("users")
            .document(userId)
            .set(user)
            .addOnSuccessListener {
                hideLoading()
                Log.d("RegisterActivity", "Usuario creado en Firestore: $userId")
                Toast.makeText(this, R.string.register_success, Toast.LENGTH_SHORT).show()

                // Navegar a HomeActivity
                val intent = Intent(this, HomeActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { exception ->
                hideLoading()
                Log.e("RegisterActivity", "Error al crear documento: ${exception.message}")

                // Eliminar usuario de Auth si falla Firestore
                auth.currentUser?.delete()

                Toast.makeText(
                    this,
                    "Error al crear perfil: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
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