package es.elorrieta.gymapp.utils

import android.content.Context
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import es.elorrieta.gymapp.R
import es.elorrieta.gymapp.bd.GymDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object CabeceraHelper {

    fun configurar(fragment: Fragment, view: View, nombre: String) {

        val cabecera = view.findViewById<View>(R.id.cabecera)

        val titulo = cabecera.findViewById<TextView>(R.id.txtTituloCabecera)
        val nivel = cabecera.findViewById<TextView>(R.id.txtNivelCabecera)

        // Mostrar el nombre de la pantalla
        titulo.text = nombre

        // Recuperar el ID del usuario conectado
        val contexto = fragment.requireContext()

        val prefs = contexto.getSharedPreferences(
            "gymapp_prefs", Context.MODE_PRIVATE
        )

        val usuarioId = prefs.getLong("usuarioId", -1L)

        // Obtener la base de datos
        val db = GymDatabase(contexto)

        // Consultar el usuario en ROOM
        fragment.viewLifecycleOwner.lifecycleScope.launch {

            val usuario = withContext(Dispatchers.IO) {
                db.getUsuarioDao().getById(usuarioId)
            }

            // Mostrar el nivel real
            if (usuario != null) {
                nivel.text = "Nivel ${usuario.nivel}"
            } else {
                nivel.text = "Nivel no disponible"
            }
        }
    }
}
