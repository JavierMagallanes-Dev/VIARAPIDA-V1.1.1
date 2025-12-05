package com.viarapida.app.activities

import android.app.ProgressDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.widget.Button
import android.widget.GridLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.viarapida.app.R
import com.viarapida.app.databinding.ActivitySeatSelectionBinding

class SeatSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeatSelectionBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var progressDialog: ProgressDialog

    private var routeId: String = ""
    private var origin: String = ""
    private var destination: String = ""
    private var departureTime: String = ""
    private var price: Double = 0.0
    private var occupiedSeats: List<Int> = emptyList()
    private var selectedSeat: Int? = null

    private val totalSeats = 40
    private val columns = 4
    private val seatButtons = mutableListOf<Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySeatSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar Firebase
        db = FirebaseFirestore.getInstance()

        // Configurar ProgressDialog
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage(getString(R.string.loading))
        progressDialog.setCancelable(false)

        // Obtener datos del Intent
        getIntentData()

        // Mostrar información de la ruta
        displayRouteInfo()

        // Cargar asientos ocupados desde Firebase
        loadOccupiedSeats()

        setupListeners()

        Log.d("SeatSelection", "Ruta: $origin → $destination, RouteID: $routeId")
    }

    private fun getIntentData() {
        routeId = intent.getStringExtra("routeId") ?: ""
        origin = intent.getStringExtra("origin") ?: ""
        destination = intent.getStringExtra("destination") ?: ""
        departureTime = intent.getStringExtra("departureTime") ?: ""
        price = intent.getDoubleExtra("price", 0.0)
    }

    private fun displayRouteInfo() {
        binding.tvRouteInfo.text = "$origin → $destination"
        binding.tvDepartureTime.text = "Salida: $departureTime"
        binding.tvPrice.text = "Precio: S/. %.2f".format(price)
    }

    private fun loadOccupiedSeats() {
        showLoading()

        db.collection("routes")
            .document(routeId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    occupiedSeats = document.get("occupiedSeats") as? List<Int> ?: emptyList()
                    Log.d("SeatSelection", "Asientos ocupados: $occupiedSeats")

                    // Crear el mapa de asientos
                    createSeatMap()
                    hideLoading()
                } else {
                    hideLoading()
                    Toast.makeText(this, "Error: Ruta no encontrada", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener { exception ->
                hideLoading()
                Log.e("SeatSelection", "Error al cargar asientos: ${exception.message}")
                Toast.makeText(this, "Error: ${exception.message}", Toast.LENGTH_LONG).show()
                finish()
            }
    }

    private fun createSeatMap() {
        val gridLayout = binding.gridSeats
        gridLayout.columnCount = columns
        gridLayout.rowCount = totalSeats / columns

        seatButtons.clear()

        for (seatNumber in 1..totalSeats) {
            val button = Button(this).apply {
                text = seatNumber.toString()
                textSize = 14f

                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(8, 8, 8, 8)
                }
                layoutParams = params
                gravity = Gravity.CENTER

                // Determinar el estado del asiento
                if (occupiedSeats.contains(seatNumber)) {
                    // Asiento ocupado
                    setBackgroundColor(getColor(R.color.seat_occupied))
                    setTextColor(Color.WHITE)
                    isEnabled = false
                } else {
                    // Asiento disponible
                    setBackgroundColor(getColor(R.color.seat_available))
                    setTextColor(Color.WHITE)
                    isEnabled = true

                    setOnClickListener {
                        onSeatClicked(seatNumber)
                    }
                }
            }

            seatButtons.add(button)
            gridLayout.addView(button)
        }
    }

    private fun onSeatClicked(seatNumber: Int) {
        // Deseleccionar el asiento anterior
        selectedSeat?.let { previousSeat ->
            val previousButton = seatButtons[previousSeat - 1]
            previousButton.setBackgroundColor(getColor(R.color.seat_available))
        }

        // Seleccionar el nuevo asiento
        selectedSeat = seatNumber
        val button = seatButtons[seatNumber - 1]
        button.setBackgroundColor(getColor(R.color.seat_selected))

        // Actualizar el texto de asiento seleccionado
        binding.tvSelectedSeat.text = "Asiento seleccionado: $seatNumber"

        Log.d("SeatSelection", "Asiento seleccionado: $seatNumber")
    }

    private fun setupListeners() {
        binding.btnConfirmSeat.setOnClickListener {
            if (selectedSeat == null) {
                Toast.makeText(this, R.string.no_seat_selected, Toast.LENGTH_SHORT).show()
            } else {
                // Navegar a PurchaseActivity con el asiento seleccionado
                val intent = Intent(this, PurchaseActivity::class.java)
                intent.putExtra("routeId", routeId)
                intent.putExtra("origin", origin)
                intent.putExtra("destination", destination)
                intent.putExtra("departureTime", departureTime)
                intent.putExtra("price", price)
                intent.putExtra("seatNumber", selectedSeat!!)
                startActivity(intent)
            }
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