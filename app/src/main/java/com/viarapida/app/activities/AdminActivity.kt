package com.viarapida.app.activities

import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.viarapida.app.R
import com.viarapida.app.adapters.TicketsAdapter
import com.viarapida.app.databinding.ActivityAdminBinding
import com.viarapida.app.models.Ticket

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var ticketsAdapter: TicketsAdapter
    private lateinit var progressDialog: ProgressDialog
    private val ticketsList = mutableListOf<Ticket>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar Firebase
        db = FirebaseFirestore.getInstance()

        // Configurar ProgressDialog
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage(getString(R.string.loading))
        progressDialog.setCancelable(false)

        setupRecyclerView()
        loadAllTickets()

        Log.d("AdminActivity", "Panel administrador iniciado")
    }

    private fun setupRecyclerView() {
        ticketsAdapter = TicketsAdapter(
            tickets = ticketsList,
            onTicketClick = { ticket ->
                openTicketDetail(ticket)
            },
            isAdminMode = true, // Modo administrador
            onChangeStatus = { ticket ->
                showChangeStatusConfirmation(ticket)
            }
        )

        binding.rvAllTickets.apply {
            layoutManager = LinearLayoutManager(this@AdminActivity)
            adapter = ticketsAdapter
        }
    }

    private fun loadAllTickets() {
        showLoading()

        db.collection("tickets")
            .orderBy("purchaseDate", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->
                hideLoading()

                ticketsList.clear()

                for (document in documents) {
                    val ticket = document.toObject(Ticket::class.java)
                    ticket.id = document.id
                    ticketsList.add(ticket)
                }

                Log.d("AdminActivity", "Total tickets en el sistema: ${ticketsList.size}")

                updateStatistics()

                if (ticketsList.isEmpty()) {
                    binding.tvNoTickets.visibility = View.VISIBLE
                    binding.rvAllTickets.visibility = View.GONE
                } else {
                    binding.tvNoTickets.visibility = View.GONE
                    binding.rvAllTickets.visibility = View.VISIBLE
                    ticketsAdapter.updateList(ticketsList)
                }
            }
            .addOnFailureListener { exception ->
                hideLoading()
                Log.e("AdminActivity", "Error al cargar tickets: ${exception.message}")
                Toast.makeText(
                    this,
                    "Error al cargar tickets: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun updateStatistics() {
        val totalTickets = ticketsList.size
        val activeTickets = ticketsList.count { it.isActive() }
        val usedTickets = ticketsList.count { !it.isActive() }
        val totalRevenue = ticketsList.sumOf { it.price }

        binding.apply {
            tvTotalTickets.text = "Total: $totalTickets tickets"
            tvActiveTickets.text = "Activos: $activeTickets"
            tvUsedTickets.text = "Usados: $usedTickets"
            tvTotalRevenue.text = "Ingresos: S/. %.2f".format(totalRevenue)
        }

        Log.d("AdminActivity", "Estadísticas - Total: $totalTickets, Activos: $activeTickets, Usados: $usedTickets")
    }

    private fun showChangeStatusConfirmation(ticket: Ticket) {
        AlertDialog.Builder(this)
            .setTitle("Cambiar Estado")
            .setMessage(R.string.confirm_status_change)
            .setPositiveButton(R.string.yes) { _, _ ->
                changeTicketStatus(ticket)
            }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    private fun changeTicketStatus(ticket: Ticket) {
        showLoading()

        db.collection("tickets")
            .document(ticket.id)
            .update("status", "Usado")
            .addOnSuccessListener {
                hideLoading()
                Log.d("AdminActivity", "Estado del ticket ${ticket.id} actualizado a Usado")
                Toast.makeText(this, R.string.status_updated, Toast.LENGTH_SHORT).show()

                // Recargar la lista de tickets
                loadAllTickets()
            }
            .addOnFailureListener { exception ->
                hideLoading()
                Log.e("AdminActivity", "Error al actualizar estado: ${exception.message}")
                Toast.makeText(
                    this,
                    "Error al actualizar: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun openTicketDetail(ticket: Ticket) {
        val intent = Intent(this, TicketDetailActivity::class.java)
        intent.putExtra("ticketId", ticket.id)
        startActivity(intent)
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