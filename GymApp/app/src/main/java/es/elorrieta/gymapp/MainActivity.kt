package es.elorrieta.gymapp

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import es.elorrieta.gymapp.bd.DatosIniciales
import es.elorrieta.gymapp.bd.GymDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Recuperar preferencias guardadas
        val prefs = getSharedPreferences("gymapp_prefs", MODE_PRIVATE)

        // Recuperar y aplicar tema
        val oscuro = prefs.getBoolean("temaOscuro", false)

        if (oscuro) {
            AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_YES
            )
        } else {
            AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        // Recuperar y aplicar idioma
        val idioma = prefs.getString("idioma", "es")

        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(idioma)
        )

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Base de datos ROOM (Singleton): la misma instancia para toda la App
        val db = GymDatabase(this)

        // UNA SOLA corrutina: primero la precarga y DESPUÉS el test (en orden)
        lifecycleScope.launch(Dispatchers.IO) {
            // Precarga de datos de prueba (UD4.2)
            DatosIniciales.cargarSiVacia(db)

            // ---------- TEST (BORRAR antes de entregar) ----------
            val usuarios = db.getUsuarioDao().getAll()
            Log.d("TestBD", "===== USUARIOS (${usuarios.size}) =====")
            for ((id, login, _, nombre, apellidos, _, _, tipo, nivel) in usuarios) {
                Log.d("TestBD", "$id · $login · $nombre $apellidos · $tipo · nivel $nivel")
            }

            val workouts = db.getWorkoutDao().getAll()
            Log.d("TestBD", "===== WORKOUTS (${workouts.size}) =====")
            for ((id, nombre, nivel, video1) in workouts) {
                val numEjercicios = db.getEjercicioDao().contarDeWorkout(id)
                val video = if (video1 != null) "con vídeo" else "sin vídeo"
                Log.d("TestBD", "$id · $nombre · nivel $nivel · $video · $numEjercicios ejercicios")
            }
            // ---------- FIN TEST ----------
        }



    }
}