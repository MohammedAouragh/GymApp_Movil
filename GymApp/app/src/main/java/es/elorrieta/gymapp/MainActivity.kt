package es.elorrieta.gymapp

import android.os.Bundle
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

        // Corrutina en el hilo IO: carga los datos iniciales si la base de datos está vacía
        lifecycleScope.launch(Dispatchers.IO) {
            // Precarga de datos de prueba (UD4.2)
            DatosIniciales.cargarSiVacia(db)
        }
    }
}