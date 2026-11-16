package es.elorrieta.gymapp

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import es.elorrieta.gymapp.bd.DatosIniciales
import es.elorrieta.gymapp.bd.GymDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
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

        // Precarga de datos de prueba (UD4.2).
        // Corrutina en Dispatchers.IO: el acceso a ROOM NO puede hacerse en el hilo principal
        lifecycleScope.launch(Dispatchers.IO) {
            DatosIniciales.cargarSiVacia(db)
        }
        lifecycleScope.launch(Dispatchers.IO) {
            DatosIniciales.cargarSiVacia(db)

            // TEST (borrar al terminar): listar usuarios y workouts de la BD

            // Lista de usuarios
            val usuarios = db.getUsuarioDao().getAll()
            Log.d("TestBD", "===== USUARIOS (${usuarios.size}) =====")
            for (u in usuarios) {
                Log.d("TestBD", "${u.id} · ${u.login} · ${u.nombre} ${u.apellidos} · ${u.tipo} · nivel ${u.nivel}")
            }

            // Lista de workouts (ya vienen ordenados por nivel)
            val workouts = db.getWorkoutDao().getAll()
            Log.d("TestBD", "===== WORKOUTS (${workouts.size}) =====")
            for (w in workouts) {
                val numEjercicios = db.getEjercicioDao().contarDeWorkout(w.id)
                val video = if (w.video != null) "con vídeo" else "sin vídeo"
                Log.d("TestBD", "${w.id} · ${w.nombre} · nivel ${w.nivel} · $video · $numEjercicios ejercicios")
            }
        }
    }
}