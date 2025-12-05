package com.viarapida.app.activities

import android.app.ProgressDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter
import com.viarapida.app.R
import com.viarapida.app.databinding.ActivityTicketDetailBinding
import com.viarapida.app.models.Ticket

class TicketDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTicketDetailBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var progressDialog: ProgressDialog
    private var ticketId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTicketDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar Firebase
        db = FirebaseFirestore.getInstance()

        // Configurar ProgressDialog
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage(getString(R.string.loading))
        progressDialog.setCancelable(false)

        // Obtener ID del ticket del Intent
        ticketId = intent.getStringExtra("ticketId") ?: ""

        if (ticketId.isEmpty()) {
            Toast.makeText(this, "Error: ID de ticket inválido", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Cargar datos del ticket
        loadTicketData()

        setupListeners()

        Log.d("TicketDetail", "Mostrando ticket: $ticketId")
    }

    private fun loadTicketData() {
        showLoading()

        db.collection("tickets")
            .document(ticketId)
            .get()
            .addOnSuccessListener { document ->
                hideLoading()

                if (document.exists()) {
                    val ticket = document.toObject(Ticket::class.java)
                    ticket?.id = document.id

                    if (ticket != null) {
                        displayTicketInfo(ticket)
                        generateQRCode(ticket.id)
                    } else {
                        Toast.makeText(this, "Error al cargar ticket", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                } else {
                    Toast.makeText(this, "Ticket no encontrado", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            .addOnFailureListener { exception ->
                hideLoading()
                Log.e("TicketDetail", "Error al cargar ticket: ${exception.message}")
                Toast.makeText(
                    this,
                    "Error: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
    }

    private fun displayTicketInfo(ticket: Ticket) {
        binding.apply {
            tvTicketCode.text = "Ticket: ${ticket.id.take(8).uppercase()}"
            tvPassengerName.text = ticket.passengerName
            tvPassengerDNI.text = "DNI: ${ticket.passengerDNI}"
            tvRoute.text = ticket.getRouteInfo()
            tvDepartureTime.text = "Salida: ${ticket.departureTime}"
            tvSeatNumber.text = "Asiento: ${ticket.seatNumber}"
            tvPrice.text = ticket.getFormattedPrice()
            tvPurchaseDate.text = ticket.getFormattedPurchaseDate()
            tvStatus.text = ticket.status

            // Color del estado
            if (ticket.isActive()) {
                tvStatus.setTextColor(getColor(R.color.success))
            } else {
                tvStatus.setTextColor(getColor(R.color.error))
            }
        }

        Log.d("TicketDetail", "Ticket mostrado: ${ticket.passengerName} - Asiento ${ticket.seatNumber}")
    }

    private fun generateQRCode(ticketId: String) {
        try {
            val qrCodeWriter = QRCodeWriter()
            val size = 512 // Tamaño del QR en píxeles

            // Generar el QR con el ID del ticket
            val bitMatrix = qrCodeWriter.encode(
                ticketId,
                BarcodeFormat.QR_CODE,
                size,
                size
            )

            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)

            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(
                        x,
                        y,
                        if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
                    )
                }
            }

            binding.ivQRCode.setImageBitmap(bitmap)
            Log.d("TicketDetail", "Código QR generado exitosamente")

        } catch (e: WriterException) {
            Log.e("TicketDetail", "Error al generar QR: ${e.message}")
            Toast.makeText(this, "Error al generar código QR", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupListeners() {
        binding.btnBackHome.setOnClickListener {
            // Volver a HomeActivity
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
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