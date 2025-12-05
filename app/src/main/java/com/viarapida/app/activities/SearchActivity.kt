package com.viarapida.app.activities

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.viarapida.app.R
import com.viarapida.app.adapters.RoutesAdapter
import com.viarapida.app.databinding.ActivitySearchBinding
import com.viarapida.app.models.Route
import com.viarapida.app.utils.Validators

class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var routesAdapter: RoutesAdapter
    private lateinit var progressDialog: ProgressDialog
    private val routesList = mutableListOf<Route>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar Firestore
        db = FirebaseFirestore.getInstance()

        // Configurar ProgressDialog
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage(getString(R.string.loading))
        progressDialog.setCancelable(false)

        setupSpinners()
        setupRecyclerView()
        setupListeners()

        Log.d("SearchActivity", "SearchActivity iniciado")
    }

    private fun setupSpinners() {
        val cities = arrayOf("Seleccionar ciudad", "Ayacucho", "Lima", "Huancayo")

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, cities)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.spinnerOrigin.adapter = adapter
        binding.spinnerDestination.adapter = adapter
    }

    private fun setupRecyclerView() {
        routesAdapter = RoutesAdapter(routesList) { route ->
            onRouteSelected(route)
        }

        binding.rvRoutes.apply {
            layoutManager = LinearLayoutManager(this@SearchActivity)
            adapter = routesAdapter
        }
    }

    private fun setupListeners() {
        binding.btnSearch.setOnClickListener {
            performSearch()
        }
    }

    private fun performSearch() {
        val origin = binding.spinnerOrigin.selectedItem.toString()
        val destination = binding.spinnerDestination.selectedItem.toString()

        // Validar selección
        if (origin == "Seleccionar ciudad" || destination == "Seleccionar ciudad") {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show()
            return
        }

        if (!Validators.areLocationsDifferent(origin, destination)) {
            Toast.makeText(this, R.string.error_same_origin_destination, Toast.LENGTH_SHORT).show()
            return
        }

        // Buscar rutas en Firestore
        searchRoutes(origin, destination)
    }

    private fun searchRoutes(origin: String, destination: String) {
        showLoading()

        db.collection("routes")
            .whereEqualTo("origin", origin)
            .whereEqualTo("destination", destination)
            .get()
            .addOnSuccessListener { documents ->
                hideLoading()

                routesList.clear()

                for (document in documents) {
                    val route = document.toObject(Route::class.java)
                    route.id = document.id
                    routesList.add(route)
                }

                Log.d("SearchActivity", "Rutas encontradas: ${routesList.size}")

                if (routesList.isEmpty()) {
                    binding.tvNoRoutes.visibility = View.VISIBLE
                    binding.rvRoutes.visibility = View.GONE
                    Toast.makeText(this, R.string.no_routes_found, Toast.LENGTH_SHORT).show()
                } else {
                    binding.tvNoRoutes.visibility = View.GONE
                    binding.rvRoutes.visibility = View.VISIBLE
                    routesAdapter.updateList(routesList)
                }
            }
            .addOnFailureListener { exception ->
                hideLoading()
                Log.e("SearchActivity", "Error al buscar rutas: ${exception.message}")
                Toast.makeText(
                    this,
                    "Error al buscar rutas: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun onRouteSelected(route: Route) {
        // Verificar que hay asientos disponibles
        if (route.getAvailableSeatsCount() <= 0) {
            Toast.makeText(this, "No hay asientos disponibles", Toast.LENGTH_SHORT).show()
            return
        }

        // Navegar a selección de asiento
        val intent = Intent(this, SeatSelectionActivity::class.java)
        intent.putExtra("routeId", route.id)
        intent.putExtra("origin", route.origin)
        intent.putExtra("destination", route.destination)
        intent.putExtra("departureTime", route.departureTime)
        intent.putExtra("price", route.price)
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