package com.viarapida.app.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.viarapida.app.R

class SplashActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val splashDuration = 2000L // 2 segundos

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Inicializar Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Esperar 2 segundos y verificar autenticación
        Handler(Looper.getMainLooper()).postDelayed({
            checkUserAuthentication()
        }, splashDuration)
    }

    private fun checkUserAuthentication() {
        val currentUser = auth.currentUser

        if (currentUser != null) {
            // Usuario ya autenticado, ir a Home
            startActivity(Intent(this, HomeActivity::class.java))
        } else {
            // No hay usuario, ir a Login
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish()
    }
}