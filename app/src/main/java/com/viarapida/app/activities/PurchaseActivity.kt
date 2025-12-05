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
import com.viarapida.app.databinding.ActivityPurchaseBinding
import com.viarapida.app.utils.Validators

class PurchaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPurchaseBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var progressDialog: ProgressDialog

    private var routeId: String = ""
    private var origin: String = ""
    private var destination: String = ""
    private var departureTime: String = ""
    private var price: Double = 0.0
    private var seatNumber: Int = 0
    private var userName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPurchaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar Firebase
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Configurar ProgressDialog
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage(getString(R.string.loading))
        progressDialog.setCancelable(false)

        // Obtener datos del Intent
        getIntentData()

        // Cargar datos del usuario
        loadUserData()

        // Mostrar información de la ruta
        displayRouteInfo()

        setupListeners()

        Log.d("PurchaseActivity", "Compra iniciada - Asiento: $seatNumber")
    }

    private fun getIntentData() {
        routeId = intent.getStringExtra("routeId") ?: ""
        origin = intent.getStringExtra("origin") ?: ""
        destination = intent.getStringExtra("destination") ?: ""
        departureTime = intent.getStringExtra("departureTime") ?: ""
        price = intent.getDoubleExtra("price", 0.0)
        seatNumber = intent.getIntExtra("seatNumber", 0)
    }

    private fun loadUserData() {
        val userId = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    userName = document.getString("name") ?: "Usuario"
                    Log.d("PurchaseActivity", "Usuario cargado: $userName")
                }
            }
            .addOnFailureListener { exception ->
                Log.e("PurchaseActivity", "Error al cargar usuario: ${exception.message}")
            }
    }

    private fun displayRouteInfo() {
        binding.tvRouteDetails.text = "$origin → $destination\nSalida: $departureTime"
        binding.tvSeatNumber.text = "Asiento: $seatNumber"
        binding.tvTotalPrice.text = "S/. %.2f".format(price)
    }

    private fun setupListeners() {
        binding.btnConfirmPurchase.setOnClickListener {
            attemptPurchase()
        }
    }

    private fun attemptPurchase() {
        val passengerName = binding.etPassengerName.text.toString().trim()
        val passengerDNI = binding.etPassengerDNI.text.toString().trim()

        // Validaciones
        if (!validateInputs(passengerName, passengerDNI)) {
            return
        }

        // Crear ticket en Firestore
        createTicket(passengerName, passengerDNI)
    }

    private fun validateInputs(name: String, dni: String): Boolean {
        // Validar campos vacíos
        if (!Validators.isNotEmpty(name) || !Validators.isNotEmpty(dni)) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show()
            return false
        }

        // Validar nombre
        if (!Validators.isValidName(name)) {
            binding.etPassengerName.error = "El nombre debe tener al menos 3 caracteres"
            return false
        }

        // Validar DNI
        if (!Validators.isValidDNI(dni)) {
            binding.etPassengerDNI.error = getString(R.string.error_invalid_dni)
            return false
        }

        return true
    }

    private fun createTicket(passengerName: String, passengerDNI: String) {
        showLoading()

        val userId = auth.currentUser?.uid ?: ""

        val ticket = hashMapOf(
            "userId" to userId,
            "userName" to userName,
            "routeId" to routeId,
            "passengerName" to passengerName,
            "passengerDNI" to passengerDNI,
            "seatNumber" to seatNumber,
            "origin" to origin,
            "destination" to destination,
            "departureTime" to departureTime,
            "price" to price,
            "purchaseDate" to FieldValue.serverTimestamp(),
            "status" to "Activo"
        )

        db.collection("tickets")
            .add(ticket)
            .addOnSuccessListener { documentReference ->
                val ticketId = documentReference.id
                Log.d("PurchaseActivity", "Ticket creado: $ticketId")

                // Actualizar asientos ocupados en la ruta
                updateRouteSeats(ticketId)
            }
            .addOnFailureListener { exception ->
                hideLoading()
                Log.e("PurchaseActivity", "Error al crear ticket: ${exception.message}")
                Toast.makeText(
                    this,
                    "Error al crear ticket: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun updateRouteSeats(ticketId: String) {
        db.collection("routes")
            .document(routeId)
            .update("occupiedSeats", FieldValue.arrayUnion(seatNumber))
            .addOnSuccessListener {
                hideLoading()
                Log.d("PurchaseActivity", "Asiento $seatNumber marcado como ocupado")
                Toast.makeText(this, R.string.purchase_success, Toast.LENGTH_SHORT).show()

                // Navegar a TicketDetailActivity
                val intent = Intent(this, TicketDetailActivity::class.java)
                intent.putExtra("ticketId", ticketId)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(intent)
                finish()
            }
            .addOnFailureListener { exception ->
                hideLoading()
                Log.e("PurchaseActivity", "Error al actualizar asientos: ${exception.message}")
                Toast.makeText(
                    this,
                    "Ticket creado pero hubo un error al actualizar asientos",
                    Toast.LENGTH_LONG
                ).show()

                // Navegar igual al detalle del ticket
                val intent = Intent(this, TicketDetailActivity::class.java)
                intent.putExtra("ticketId", ticketId)
                startActivity(intent)
                finish()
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