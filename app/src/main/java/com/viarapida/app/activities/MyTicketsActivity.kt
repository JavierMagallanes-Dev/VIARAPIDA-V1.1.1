package com.viarapida.app.activities

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.viarapida.app.R
import com.viarapida.app.adapters.TicketsAdapter
import com.viarapida.app.databinding.ActivityMyTicketsBinding
import com.viarapida.app.models.Ticket

class MyTicketsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyTicketsBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var ticketsAdapter: TicketsAdapter
    private lateinit var progressDialog: ProgressDialog
    private val ticketsList = mutableListOf<Ticket>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyTicketsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar Firebase
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Configurar ProgressDialog
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage(getString(R.string.loading))
        progressDialog.setCancelable(false)

        setupRecyclerView()
        loadMyTickets()

        Log.d("MyTickets", "Cargando tickets del usuario: ${auth.currentUser?.uid}")
    }

    private fun setupRecyclerView() {
        ticketsAdapter = TicketsAdapter(
            tickets = ticketsList,
            onTicketClick = { ticket ->
                openTicketDetail(ticket)
            },
            isAdminMode = false // Modo usuario normal
        )

        binding.rvMyTickets.apply {
            layoutManager = LinearLayoutManager(this@MyTicketsActivity)
            adapter = ticketsAdapter
        }
    }

    private fun loadMyTickets() {
        showLoading()

        val userId = auth.currentUser?.uid ?: ""

        db.collection("tickets")
            .whereEqualTo("userId", userId)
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

                Log.d("MyTickets", "Tickets cargados: ${ticketsList.size}")

                if (ticketsList.isEmpty()) {
                    binding.tvNoTickets.visibility = View.VISIBLE
                    binding.rvMyTickets.visibility = View.GONE
                } else {
                    binding.tvNoTickets.visibility = View.GONE
                    binding.rvMyTickets.visibility = View.VISIBLE
                    ticketsAdapter.updateList(ticketsList)
                }
            }
            .addOnFailureListener { exception ->
                hideLoading()
                Log.e("MyTickets", "Error al cargar tickets: ${exception.message}")
                Toast.makeText(
                    this,
                    "Error al cargar tickets: ${exception.message}",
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

    override fun onResume() {
        super.onResume()
        // Recargar tickets al volver a la pantalla
        loadMyTickets()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (progressDialog.isShowing) {
            progressDialog.dismiss()
        }
    }
}