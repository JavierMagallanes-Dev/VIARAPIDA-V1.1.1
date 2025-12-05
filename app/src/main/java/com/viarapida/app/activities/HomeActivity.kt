package com.viarapida.app.activities

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.viarapida.app.R
import com.viarapida.app.databinding.ActivityHomeBinding

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var isAdmin = false
    private var userName = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar Firebase
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Verificar que hay usuario autenticado
        if (auth.currentUser == null) {
            redirectToLogin()
            return
        }

        // Cargar datos del usuario
        loadUserData()

        // Inicializar rutas predeterminadas (solo primera vez)
        initializeDefaultRoutes()

        setupListeners()

        Log.d("HomeActivity", "HomeActivity iniciado para usuario: ${auth.currentUser?.uid}")
    }

    private fun loadUserData() {
        val userId = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    userName = document.getString("name") ?: "Usuario"
                    isAdmin = document.getBoolean("isAdmin") ?: false

                    binding.tvWelcome.text = "Bienvenido, $userName"

                    // Mostrar botón de admin solo si es administrador
                    binding.btnAdmin.visibility = if (isAdmin) View.VISIBLE else View.GONE

                    Log.d("HomeActivity", "Usuario cargado: $userName, Admin: $isAdmin")
                } else {
                    Log.e("HomeActivity", "Documento de usuario no existe")
                    Toast.makeText(this, "Error al cargar perfil", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { exception ->
                Log.e("HomeActivity", "Error al cargar usuario: ${exception.message}")
                Toast.makeText(this, "Error: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun initializeDefaultRoutes() {
        val prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val isFirstTime = prefs.getBoolean("isFirstTime", true)

        if (isFirstTime) {
            Log.d("HomeActivity", "Primera vez, creando rutas predeterminadas...")
            createDefaultRoutes()
            prefs.edit().putBoolean("isFirstTime", false).apply()
        } else {
            Log.d("HomeActivity", "Rutas ya creadas anteriormente")
        }
    }

    private fun createDefaultRoutes() {
        val routes = listOf(
            hashMapOf(
                "origin" to "Ayacucho",
                "destination" to "Lima",
                "departureTime" to "08:00 AM",
                "price" to 50.0,
                "totalSeats" to 40,
                "occupiedSeats" to listOf<Int>()
            ),
            hashMapOf(
                "origin" to "Ayacucho",
                "destination" to "Lima",
                "departureTime" to "10:00 PM",
                "price" to 45.0,
                "totalSeats" to 40,
                "occupiedSeats" to listOf<Int>()
            ),
            hashMapOf(
                "origin" to "Lima",
                "destination" to "Ayacucho",
                "departureTime" to "09:00 PM",
                "price" to 50.0,
                "totalSeats" to 40,
                "occupiedSeats" to listOf<Int>()
            ),
            hashMapOf(
                "origin" to "Ayacucho",
                "destination" to "Huancayo",
                "departureTime" to "06:00 AM",
                "price" to 30.0,
                "totalSeats" to 40,
                "occupiedSeats" to listOf<Int>()
            ),
            hashMapOf(
                "origin" to "Huancayo",
                "destination" to "Ayacucho",
                "departureTime" to "07:00 AM",
                "price" to 30.0,
                "totalSeats" to 40,
                "occupiedSeats" to listOf<Int>()
            )
        )

        routes.forEach { route ->
            db.collection("routes")
                .add(route)
                .addOnSuccessListener { documentReference ->
                    Log.d("HomeActivity", "Ruta creada: ${route["origin"]} → ${route["destination"]} (ID: ${documentReference.id})")
                }
                .addOnFailureListener { exception ->
                    Log.e("HomeActivity", "Error al crear ruta: ${exception.message}")
                }
        }
    }

    private fun setupListeners() {
        // Buscar rutas
        binding.btnSearchRoutes.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }

        // Mis tickets
        binding.btnMyTickets.setOnClickListener {
            startActivity(Intent(this, MyTicketsActivity::class.java))
        }

        // Panel administrador
        binding.btnAdmin.setOnClickListener {
            startActivity(Intent(this, AdminActivity::class.java))
        }

        // Cerrar sesión
        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Cerrar Sesión")
            .setMessage("¿Estás seguro que deseas cerrar sesión?")
            .setPositiveButton(R.string.yes) { _, _ ->
                performLogout()
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun performLogout() {
        auth.signOut()
        Log.d("HomeActivity", "Sesión cerrada")
        redirectToLogin()
    }

    private fun redirectToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}